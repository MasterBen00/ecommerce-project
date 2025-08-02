<?php

namespace Database\Factories;

use App\Models\Payment;
use App\Models\User;
use Illuminate\Database\Eloquent\Factories\Factory;

/**
 * @extends \Illuminate\Database\Eloquent\Factories\Factory<\App\Models\Payment>
 */
class PaymentFactory extends Factory
{
    /**
     * The name of the factory's corresponding model.
     *
     * @var string
     */
    protected $model = Payment::class;

    /**
     * Define the model's default state.
     *
     * @return array<string, mixed>
     */
    public function definition(): array
    {
        $currencies = ['USD', 'EUR', 'GBP', 'JPY'];
        $paymentMethods = ['card', 'bank_transfer', 'wallet'];
        $statuses = ['pending', 'completed', 'failed'];

        return [
            'transaction_id' => Payment::generateTransactionId(),
            'user_id' => User::factory(),
            'customer_name' => $this->faker->name(),
            'customer_email' => $this->faker->safeEmail(),
            'amount' => $this->faker->randomFloat(2, 1, 1000),
            'currency' => $this->faker->randomElement($currencies),
            'payment_method' => $this->faker->randomElement($paymentMethods),
            'status' => $this->faker->randomElement($statuses),
            'description' => $this->faker->optional()->sentence(),
            'metadata' => [
                'ip_address' => $this->faker->ipv4(),
                'user_agent' => $this->faker->userAgent(),
                'created_at' => now()->toISOString(),
            ],
            'processed_at' => $this->faker->optional()->dateTimeBetween('-1 month', 'now'),
            'gateway_response' => $this->faker->optional()->sentence(),
        ];
    }

    /**
     * Indicate that the payment is pending.
     */
    public function pending(): static
    {
        return $this->state(fn(array $attributes) => [
            'status' => 'pending',
            'processed_at' => null,
            'gateway_response' => null,
        ]);
    }

    /**
     * Indicate that the payment is completed.
     */
    public function completed(): static
    {
        return $this->state(fn(array $attributes) => [
            'status' => 'completed',
            'processed_at' => $this->faker->dateTimeBetween('-1 month', 'now'),
            'gateway_response' => 'Payment processed successfully',
        ]);
    }

    /**
     * Indicate that the payment failed.
     */
    public function failed(): static
    {
        return $this->state(fn(array $attributes) => [
            'status' => 'failed',
            'processed_at' => $this->faker->dateTimeBetween('-1 month', 'now'),
            'gateway_response' => 'Payment processing failed',
        ]);
    }

    /**
     * Indicate that the payment is for a specific currency.
     */
    public function currency(string $currency): static
    {
        return $this->state(fn(array $attributes) => [
            'currency' => $currency,
        ]);
    }

    /**
     * Indicate that the payment uses a specific payment method.
     */
    public function paymentMethod(string $method): static
    {
        return $this->state(fn(array $attributes) => [
            'payment_method' => $method,
        ]);
    }
}
