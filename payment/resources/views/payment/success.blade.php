<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Payment Successful - Payment Service</title>
    <script src="https://cdn.tailwindcss.com"></script>
</head>
<body class="bg-gray-50 min-h-screen">
    <div class="container mx-auto px-4 py-8">
        <div class="max-w-md mx-auto">
            <!-- Success Card -->
            <div class="bg-white rounded-lg shadow-lg p-8 text-center">
                <!-- Success Icon -->
                <div class="mx-auto flex items-center justify-center h-16 w-16 rounded-full bg-green-100 mb-6">
                    <svg class="h-8 w-8 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"></path>
                    </svg>
                </div>

                <!-- Success Message -->
                <h1 class="text-2xl font-bold text-gray-900 mb-4">Payment Successful!</h1>
                <p class="text-gray-600 mb-6">
                    Your payment has been processed successfully. You will receive a confirmation email shortly.
                </p>

                <!-- Transaction Details -->
                <div class="bg-gray-50 rounded-lg p-4 mb-6">
                    <h3 class="text-sm font-medium text-gray-900 mb-2">Transaction Details</h3>
                    <div class="text-sm text-gray-600 space-y-1">
                        <p><span class="font-medium">Status:</span> Completed</p>
                        <p><span class="font-medium">Date:</span> {{ now()->format('M d, Y H:i:s') }}</p>
                        <p><span class="font-medium">Reference:</span> <span class="font-mono text-xs">{{ 'TXN_' . strtoupper(uniqid()) . '_' . time() }}</span></p>
                    </div>
                </div>

                <!-- Action Buttons -->
                <div class="space-y-3">
                    <a 
                        href="/payment" 
                        class="w-full bg-blue-600 text-white py-3 px-4 rounded-md hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-offset-2 transition-colors inline-block"
                    >
                        Make Another Payment
                    </a>
                    <a 
                        href="/" 
                        class="w-full bg-gray-200 text-gray-800 py-3 px-4 rounded-md hover:bg-gray-300 focus:outline-none focus:ring-2 focus:ring-gray-500 focus:ring-offset-2 transition-colors inline-block"
                    >
                        Back to Home
                    </a>
                </div>
            </div>

            <!-- Additional Information -->
            <div class="mt-6 text-center text-sm text-gray-500">
                <p>If you have any questions about this payment, please contact our support team.</p>
                <p class="mt-2">Thank you for using our payment service!</p>
            </div>
        </div>
    </div>
</body>
</html> 