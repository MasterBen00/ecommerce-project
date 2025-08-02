<?php

namespace App\Http\Controllers;

use App\Models\Payment;
use App\Services\PaymentService;
use App\Traits\HasTraceId;
use Illuminate\Http\Request;
use Illuminate\Http\JsonResponse;
use Illuminate\Support\Facades\Log;
use Illuminate\Support\Facades\Validator;
use Exception;

class PaymentController extends Controller
{
    use HasTraceId;

    protected PaymentService $paymentService;

    public function __construct(PaymentService $paymentService)
    {
        $this->paymentService = $paymentService;
    }

    /**
     * Show payment form
     */
    public function showPaymentForm()
    {
        Log::channel('logstash')->info('Payment form accessed');

        return view('payment.form');
    }

    /**
     * Handle the payment request
     */
    public function payment(Request $request)
    {
        $this->logWithTraceId('info', 'Payment request received', [
            'ip' => $request->ip(),
            'user_agent' => $request->userAgent(),
        ]);

        $validator = Validator::make($request->all(), [
            'name' => ['required', 'string', 'max:255'],
            'email' => ['required', 'email', 'max:255'],
            'amount' => ['required', 'numeric', 'min:0.01', 'max:999999.99'],
            'currency' => ['required', 'string', 'size:3'],
            'description' => ['nullable', 'string', 'max:500'],
            'payment_method' => ['nullable', 'string', 'in:card,bank_transfer,wallet'],
        ]);

        if ($validator->fails()) {
            $this->logWithTraceId('warning', 'Payment validation failed', [
                'errors' => $validator->errors()->toArray(),
            ]);

            return response()->json([
                'success' => false,
                'message' => 'Validation failed',
                'errors' => $validator->errors(),
            ], 422);
        }

        try {
            $payment = $this->paymentService->createPayment($validator->validated());

            $this->logWithTraceId('info', 'Payment created for processing', [
                'transaction_id' => $payment->transaction_id,
                'amount' => $payment->amount,
                'currency' => $payment->currency,
            ]);

            return response()->json([
                'success' => true,
                'message' => 'Payment created successfully',
                'data' => [
                    'transaction_id' => $payment->transaction_id,
                    'amount' => $payment->amount,
                    'currency' => $payment->currency,
                    'status' => $payment->status,
                ],
            ]);
        } catch (Exception $e) {
            $this->logWithTraceId('error', 'Payment creation error', [
                'error' => $e->getMessage(),
                'trace' => $e->getTraceAsString(),
            ]);

            return response()->json([
                'success' => false,
                'message' => 'Payment creation failed',
                'error' => config('app.debug') ? $e->getMessage() : 'Internal server error',
            ], 500);
        }
    }

    /**
     * Process payment
     */
    public function processPayment(Request $request): JsonResponse
    {
        Log::channel('logstash')->info('Payment processing request received', [
            'transaction_id' => $request->input('transaction_id'),
        ]);

        $validator = Validator::make($request->all(), [
            'transaction_id' => ['required', 'string'],
        ]);

        if ($validator->fails()) {
            return response()->json([
                'success' => false,
                'message' => 'Invalid transaction ID',
            ], 422);
        }

        try {
            $payment = $this->paymentService->getPaymentByTransactionId($request->transaction_id);

            if (!$payment) {
                Log::channel('logstash')->warning('Payment not found for processing', [
                    'transaction_id' => $request->transaction_id,
                ]);

                return response()->json([
                    'success' => false,
                    'message' => 'Payment not found',
                ], 404);
            }

            if (!$payment->isPending()) {
                Log::channel('logstash')->warning('Payment already processed', [
                    'transaction_id' => $payment->transaction_id,
                    'status' => $payment->status,
                ]);

                return response()->json([
                    'success' => false,
                    'message' => 'Payment already processed',
                    'status' => $payment->status,
                ], 400);
            }

            $success = $this->paymentService->processPayment($payment);

            return response()->json([
                'success' => true,
                'message' => $success ? 'Payment processed successfully' : 'Payment processing failed',
                'data' => [
                    'transaction_id' => $payment->transaction_id,
                    'status' => $payment->status,
                    'processed_at' => $payment->processed_at,
                ],
            ]);
        } catch (Exception $e) {
            Log::channel('logstash')->error('Payment processing error', [
                'error' => $e->getMessage(),
                'transaction_id' => $request->input('transaction_id'),
            ]);

            return response()->json([
                'success' => false,
                'message' => 'Payment processing failed',
                'error' => config('app.debug') ? $e->getMessage() : 'Internal server error',
            ], 500);
        }
    }

    /**
     * Handle the payment callback request
     */
    public function callback(Request $request): JsonResponse
    {
        Log::channel('logstash')->info('Payment callback received', [
            'data' => $request->all(),
        ]);

        $validator = Validator::make($request->all(), [
            'transaction_id' => ['required', 'string'],
            'status' => ['required', 'string', 'in:success,failed,cancelled'],
            'gateway_response' => ['nullable', 'string'],
        ]);

        if ($validator->fails()) {
            Log::channel('logstash')->warning('Payment callback validation failed', [
                'errors' => $validator->errors()->toArray(),
            ]);

            return response()->json([
                'success' => false,
                'message' => 'Invalid callback data',
            ], 422);
        }

        try {
            $payment = $this->paymentService->handleCallback(
                $request->transaction_id,
                $request->status,
                $request->except(['transaction_id', 'status'])
            );

            return response()->json([
                'success' => true,
                'message' => 'Callback processed successfully',
                'data' => [
                    'transaction_id' => $payment->transaction_id,
                    'status' => $payment->status,
                ],
            ]);
        } catch (Exception $e) {
            Log::channel('logstash')->error('Payment callback processing error', [
                'error' => $e->getMessage(),
                'transaction_id' => $request->input('transaction_id'),
            ]);

            return response()->json([
                'success' => false,
                'message' => 'Callback processing failed',
                'error' => config('app.debug') ? $e->getMessage() : 'Internal server error',
            ], 500);
        }
    }

    /**
     * Get payment status
     */
    public function getPaymentStatus(Request $request): JsonResponse
    {
        $validator = Validator::make($request->all(), [
            'transaction_id' => ['required', 'string'],
        ]);

        if ($validator->fails()) {
            return response()->json([
                'success' => false,
                'message' => 'Invalid transaction ID',
            ], 422);
        }

        try {
            $payment = $this->paymentService->getPaymentByTransactionId($request->transaction_id);

            if (!$payment) {
                return response()->json([
                    'success' => false,
                    'message' => 'Payment not found',
                ], 404);
            }

            return response()->json([
                'success' => true,
                'data' => [
                    'transaction_id' => $payment->transaction_id,
                    'status' => $payment->status,
                    'amount' => $payment->amount,
                    'currency' => $payment->currency,
                    'customer_name' => $payment->customer_name,
                    'customer_email' => $payment->customer_email,
                    'processed_at' => $payment->processed_at,
                    'created_at' => $payment->created_at,
                ],
            ]);
        } catch (Exception $e) {
            Log::channel('logstash')->error('Payment status lookup error', [
                'error' => $e->getMessage(),
                'transaction_id' => $request->input('transaction_id'),
            ]);

            return response()->json([
                'success' => false,
                'message' => 'Failed to retrieve payment status',
            ], 500);
        }
    }

    /**
     * Get payment statistics
     */
    public function getStats(): JsonResponse
    {
        Log::channel('logstash')->info('Payment statistics requested');

        try {
            $stats = $this->paymentService->getPaymentStats();

            return response()->json([
                'success' => true,
                'data' => $stats,
            ]);
        } catch (Exception $e) {
            Log::channel('logstash')->error('Payment statistics error', [
                'error' => $e->getMessage(),
            ]);

            return response()->json([
                'success' => false,
                'message' => 'Failed to retrieve statistics',
            ], 500);
        }
    }
}
