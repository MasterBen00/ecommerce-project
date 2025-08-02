<?php

namespace Tests\Feature;

use App\Models\Payment;
use App\Models\User;
use App\Services\PaymentService;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Foundation\Testing\WithFaker;
use Tests\TestCase;

class PaymentTest extends TestCase
{
    use RefreshDatabase, WithFaker;

    protected function setUp(): void
    {
        parent::setUp();
        $this->withoutExceptionHandling();
    }

    /** @test */
    public function it_can_show_payment_form()
    {
        $response = $this->get('/payment');

        $response->assertStatus(200);
        $response->assertViewIs('payment.form');
    }

    /** @test */
    public function it_can_create_payment_via_api()
    {
        $paymentData = [
            'name' => $this->faker->name(),
            'email' => $this->faker->email(),
            'amount' => 100.50,
            'currency' => 'USD',
            'description' => 'Test payment',
            'payment_method' => 'card',
        ];

        $response = $this->postJson('/api/payments', $paymentData);

        $response->assertStatus(200)
            ->assertJsonStructure([
                'success',
                'message',
                'data' => [
                    'transaction_id',
                    'amount',
                    'currency',
                    'status',
                ],
            ]);

        $this->assertDatabaseHas('payments', [
            'customer_name' => $paymentData['name'],
            'customer_email' => $paymentData['email'],
            'amount' => $paymentData['amount'],
            'currency' => $paymentData['currency'],
            'status' => 'pending',
        ]);
    }

    /** @test */
    public function it_validates_required_fields_for_payment_creation()
    {
        $response = $this->postJson('/api/payments', []);

        $response->assertStatus(422)
            ->assertJsonValidationErrors(['name', 'email', 'amount', 'currency']);
    }

    /** @test */
    public function it_validates_email_format()
    {
        $paymentData = [
            'name' => $this->faker->name(),
            'email' => 'invalid-email',
            'amount' => 100,
            'currency' => 'USD',
        ];

        $response = $this->postJson('/api/payments', $paymentData);

        $response->assertStatus(422)
            ->assertJsonValidationErrors(['email']);
    }

    /** @test */
    public function it_validates_amount_range()
    {
        $paymentData = [
            'name' => $this->faker->name(),
            'email' => $this->faker->email(),
            'amount' => 0,
            'currency' => 'USD',
        ];

        $response = $this->postJson('/api/payments', $paymentData);

        $response->assertStatus(422)
            ->assertJsonValidationErrors(['amount']);
    }

    /** @test */
    public function it_can_process_payment()
    {
        $payment = Payment::factory()->pending()->create();

        $response = $this->postJson('/api/payments/process', [
            'transaction_id' => $payment->transaction_id,
        ]);

        $response->assertStatus(200)
            ->assertJsonStructure([
                'success',
                'message',
                'data' => [
                    'transaction_id',
                    'status',
                    'processed_at',
                ],
            ]);

        $payment->refresh();
        $this->assertContains($payment->status, ['completed', 'failed']);
        $this->assertNotNull($payment->processed_at);
    }

    /** @test */
    public function it_returns_error_for_invalid_transaction_id()
    {
        $response = $this->postJson('/api/payments/process', [
            'transaction_id' => 'invalid-id',
        ]);

        $response->assertStatus(404)
            ->assertJson([
                'success' => false,
                'message' => 'Payment not found',
            ]);
    }

    /** @test */
    public function it_prevents_processing_already_processed_payment()
    {
        $payment = Payment::factory()->completed()->create();

        $response = $this->postJson('/api/payments/process', [
            'transaction_id' => $payment->transaction_id,
        ]);

        $response->assertStatus(400)
            ->assertJson([
                'success' => false,
                'message' => 'Payment already processed',
            ]);
    }

    /** @test */
    public function it_can_handle_payment_callback()
    {
        $payment = Payment::factory()->pending()->create();

        $callbackData = [
            'transaction_id' => $payment->transaction_id,
            'status' => 'success',
            'gateway_response' => 'Payment approved',
        ];

        $response = $this->postJson('/api/payments/callback', $callbackData);

        $response->assertStatus(200)
            ->assertJson([
                'success' => true,
                'message' => 'Callback processed successfully',
            ]);

        $payment->refresh();
        $this->assertEquals('completed', $payment->status);
    }

    /** @test */
    public function it_can_handle_failed_payment_callback()
    {
        $payment = Payment::factory()->pending()->create();

        $callbackData = [
            'transaction_id' => $payment->transaction_id,
            'status' => 'failed',
            'gateway_response' => 'Insufficient funds',
        ];

        $response = $this->postJson('/api/payments/callback', $callbackData);

        $response->assertStatus(200);

        $payment->refresh();
        $this->assertEquals('failed', $payment->status);
    }

    /** @test */
    public function it_can_get_payment_status()
    {
        $payment = Payment::factory()->completed()->create();

        $response = $this->getJson('/api/payments/status?transaction_id=' . $payment->transaction_id);

        $response->assertStatus(200)
            ->assertJsonStructure([
                'success',
                'data' => [
                    'transaction_id',
                    'status',
                    'amount',
                    'currency',
                    'customer_name',
                    'customer_email',
                    'processed_at',
                    'created_at',
                ],
            ]);
    }

    /** @test */
    public function it_returns_error_for_invalid_status_lookup()
    {
        $response = $this->getJson('/api/payments/status?transaction_id=invalid-id');

        $response->assertStatus(404)
            ->assertJson([
                'success' => false,
                'message' => 'Payment not found',
            ]);
    }

    /** @test */
    public function it_can_get_payment_statistics()
    {
        // Create some test payments
        Payment::factory()->completed()->count(5)->create();
        Payment::factory()->failed()->count(2)->create();
        Payment::factory()->pending()->count(3)->create();

        $response = $this->getJson('/api/payments/stats');

        $response->assertStatus(200)
            ->assertJsonStructure([
                'success',
                'data' => [
                    'total_payments',
                    'completed_payments',
                    'failed_payments',
                    'pending_payments',
                    'total_amount',
                ],
            ]);

        $data = $response->json('data');
        $this->assertEquals(10, $data['total_payments']);
        $this->assertEquals(5, $data['completed_payments']);
        $this->assertEquals(2, $data['failed_payments']);
        $this->assertEquals(3, $data['pending_payments']);
    }

    /** @test */
    public function it_can_show_success_page()
    {
        $response = $this->get('/payment/success');

        $response->assertStatus(200);
        $response->assertViewIs('payment.success');
    }

    /** @test */
    public function it_can_show_failed_page()
    {
        $response = $this->get('/payment/failed');

        $response->assertStatus(200);
        $response->assertViewIs('payment.failed');
    }
}
