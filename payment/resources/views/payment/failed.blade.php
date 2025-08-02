<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Payment Failed - Payment Service</title>
    <script src="https://cdn.tailwindcss.com"></script>
</head>
<body class="bg-gray-50 min-h-screen">
    <div class="container mx-auto px-4 py-8">
        <div class="max-w-md mx-auto">
            <!-- Failed Card -->
            <div class="bg-white rounded-lg shadow-lg p-8 text-center">
                <!-- Failed Icon -->
                <div class="mx-auto flex items-center justify-center h-16 w-16 rounded-full bg-red-100 mb-6">
                    <svg class="h-8 w-8 text-red-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
                    </svg>
                </div>

                <!-- Failed Message -->
                <h1 class="text-2xl font-bold text-gray-900 mb-4">Payment Failed</h1>
                <p class="text-gray-600 mb-6">
                    Unfortunately, your payment could not be processed. This could be due to insufficient funds, invalid card details, or a temporary issue.
                </p>

                <!-- Error Details -->
                <div class="bg-red-50 border border-red-200 rounded-lg p-4 mb-6">
                    <h3 class="text-sm font-medium text-red-900 mb-2">What went wrong?</h3>
                    <ul class="text-sm text-red-700 space-y-1 text-left">
                        <li>• Insufficient funds in your account</li>
                        <li>• Invalid or expired card details</li>
                        <li>• Bank declined the transaction</li>
                        <li>• Temporary processing error</li>
                    </ul>
                </div>

                <!-- Action Buttons -->
                <div class="space-y-3">
                    <a 
                        href="/payment" 
                        class="w-full bg-blue-600 text-white py-3 px-4 rounded-md hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-offset-2 transition-colors inline-block"
                    >
                        Try Again
                    </a>
                    <a 
                        href="/" 
                        class="w-full bg-gray-200 text-gray-800 py-3 px-4 rounded-md hover:bg-gray-300 focus:outline-none focus:ring-2 focus:ring-gray-500 focus:ring-offset-2 transition-colors inline-block"
                    >
                        Back to Home
                    </a>
                </div>
            </div>

            <!-- Help Information -->
            <div class="mt-6 text-center text-sm text-gray-500">
                <p>Need help? Contact our support team for assistance.</p>
                <p class="mt-2">We're here to help resolve any payment issues.</p>
            </div>
        </div>
    </div>
</body>
</html> 