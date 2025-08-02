<?php

namespace App\Services;

use App\Models\Payment;
use Illuminate\Support\Facades\Log;
use Illuminate\Support\Facades\DB;
use Exception;

class PaymentService
{
    /**
     * Create a new payment transaction
     */
    public function createPayment(array $data): Payment
    {
        Log::channel('logstash')->info('Payment creation started', [
            'customer_email' => $data['email'],
            'amount' => $data['amount'],
            'currency' => $data['currency'],
        ]);

        try {
            DB::beginTransaction();

            $payment = Payment::create([
                'transaction_id' => Payment::generateTransactionId(),
                'user_id' => $data['user_id'] ?? null,
                'customer_name' => $data['name'],
                'customer_email' => $data['email'],
                'amount' => $data['amount'],
                'currency' => $data['currency'],
                'payment_method' => $data['payment_method'] ?? 'card',
                'description' => $data['description'] ?? null,
                'status' => 'pending',
                'metadata' => [
                    'ip_address' => request()->ip(),
                    'user_agent' => request()->userAgent(),
                    'created_at' => now()->toISOString(),
                ],
            ]);

            DB::commit();

            Log::channel('logstash')->info('Payment created successfully', [
                'transaction_id' => $payment->transaction_id,
                'payment_id' => $payment->id,
            ]);

            return $payment;
        } catch (Exception $e) {
            DB::rollBack();

            Log::channel('logstash')->error('Payment creation failed', [
                'error' => $e->getMessage(),
                'customer_email' => $data['email'],
            ]);

            throw $e;
        }
    }

    /**
     * Process payment (simulate payment gateway)
     */
    public function processPayment(Payment $payment): bool
    {
        Log::channel('logstash')->info('Payment processing started', [
            'transaction_id' => $payment->transaction_id,
            'amount' => $payment->amount,
        ]);

        try {
            // Simulate payment processing delay
//            sleep(2);

            // Simulate payment success (90% success rate for demo)
            $success = rand(1, 100) <= 90;
//            $success = false;

            if ($success) {
                $payment->markAsCompleted('Payment processed successfully');

                Log::channel('logstash')->info('Payment processed successfully', [
                    'transaction_id' => $payment->transaction_id,
                    'status' => 'completed',
                ]);

                return true;
            } else {
                $payment->markAsFailed('Payment processing failed');

                Log::channel('logstash')->warning('Payment processing failed', [
                    'transaction_id' => $payment->transaction_id,
                    'status' => 'failed',
                ]);

                return false;
            }
        } catch (Exception $e) {
            $payment->markAsFailed('Payment processing error: ' . $e->getMessage());

            Log::channel('logstash')->error('Payment processing error', [
                'transaction_id' => $payment->transaction_id,
                'error' => $e->getMessage(),
            ]);

            return false;
        }
    }

    /**
     * Handle payment callback
     */
    public function handleCallback(string $transactionId, string $status, array $callbackData = []): Payment
    {
        Log::channel('logstash')->info('Payment callback received', [
            'transaction_id' => $transactionId,
            'status' => $status,
            'callback_data' => $callbackData,
        ]);

        $payment = Payment::where('transaction_id', $transactionId)->firstOrFail();

        if ($status === 'success') {
            $payment->markAsCompleted(json_encode($callbackData));

            Log::channel('logstash')->info('Payment callback processed successfully', [
                'transaction_id' => $transactionId,
                'status' => 'completed',
            ]);
        } else {
            $payment->markAsFailed(json_encode($callbackData));

            Log::channel('logstash')->warning('Payment callback processed with failure', [
                'transaction_id' => $transactionId,
                'status' => 'failed',
            ]);
        }

        return $payment;
    }

    /**
     * Get payment by transaction ID
     */
    public function getPaymentByTransactionId(string $transactionId): ?Payment
    {
        Log::channel('logstash')->info('Payment lookup requested', [
            'transaction_id' => $transactionId,
        ]);

        $payment = Payment::where('transaction_id', $transactionId)->first();

        if ($payment) {
            Log::channel('logstash')->info('Payment found', [
                'transaction_id' => $transactionId,
                'status' => $payment->status,
            ]);
        } else {
            Log::channel('logstash')->warning('Payment not found', [
                'transaction_id' => $transactionId,
            ]);
        }

        return $payment;
    }

    /**
     * Get payment statistics
     */
    public function getPaymentStats(): array
    {
        $stats = [
            'total_payments' => Payment::count(),
            'completed_payments' => Payment::completed()->count(),
            'failed_payments' => Payment::failed()->count(),
            'pending_payments' => Payment::pending()->count(),
            'total_amount' => Payment::completed()->sum('amount'),
        ];

        Log::channel('logstash')->info('Payment statistics retrieved', $stats);

        return $stats;
    }
}
