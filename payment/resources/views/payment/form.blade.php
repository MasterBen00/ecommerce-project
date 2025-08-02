<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Payment Service - Make Payment</title>
    <meta name="csrf-token" content="{{ csrf_token() }}">
    <script src="https://cdn.tailwindcss.com"></script>
    <script src="https://unpkg.com/alpinejs@3.x.x/dist/cdn.min.js" defer></script>
</head>
<body class="bg-gray-50 min-h-screen">
    <div class="container mx-auto px-4 py-8">
        <div class="max-w-md mx-auto">
            <!-- Header -->
            <div class="text-center mb-8">
                <h1 class="text-3xl font-bold text-gray-900 mb-2">Payment Service</h1>
                <p class="text-gray-600">Secure payment processing</p>
            </div>

            <!-- Payment Form -->
            <div class="bg-white rounded-lg shadow-lg p-6" x-data="paymentForm()">
                <form @submit.prevent="submitPayment" class="space-y-6">
                    <!-- Customer Information -->
                    <div class="space-y-4">
                        <h3 class="text-lg font-semibold text-gray-900 border-b pb-2">Customer Information</h3>
                        
                        <div>
                            <label for="name" class="block text-sm font-medium text-gray-700 mb-1">Full Name</label>
                            <input 
                                type="text" 
                                id="name" 
                                name="name" 
                                x-model="form.name"
                                class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                                required
                            >
                            <div x-show="errors.name" x-text="errors.name" class="text-red-500 text-sm mt-1"></div>
                        </div>

                        <div>
                            <label for="email" class="block text-sm font-medium text-gray-700 mb-1">Email Address</label>
                            <input 
                                type="email" 
                                id="email" 
                                name="email" 
                                x-model="form.email"
                                class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                                required
                            >
                            <div x-show="errors.email" x-text="errors.email" class="text-red-500 text-sm mt-1"></div>
                        </div>
                    </div>

                    <!-- Payment Details -->
                    <div class="space-y-4">
                        <h3 class="text-lg font-semibold text-gray-900 border-b pb-2">Payment Details</h3>
                        
                        <div class="grid grid-cols-2 gap-4">
                            <div>
                                <label for="amount" class="block text-sm font-medium text-gray-700 mb-1">Amount</label>
                                <input 
                                    type="number" 
                                    id="amount" 
                                    name="amount" 
                                    x-model="form.amount"
                                    step="0.01" 
                                    min="0.01"
                                    class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                                    required
                                >
                                <div x-show="errors.amount" x-text="errors.amount" class="text-red-500 text-sm mt-1"></div>
                            </div>

                            <div>
                                <label for="currency" class="block text-sm font-medium text-gray-700 mb-1">Currency</label>
                                <select 
                                    id="currency" 
                                    name="currency" 
                                    x-model="form.currency"
                                    class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                                    required
                                >
                                    <option value="">Select Currency</option>
                                    <option value="USD">USD</option>
                                    <option value="EUR">EUR</option>
                                    <option value="GBP">GBP</option>
                                    <option value="JPY">JPY</option>
                                </select>
                                <div x-show="errors.currency" x-text="errors.currency" class="text-red-500 text-sm mt-1"></div>
                            </div>
                        </div>

                        <div>
                            <label for="payment_method" class="block text-sm font-medium text-gray-700 mb-1">Payment Method</label>
                            <select 
                                id="payment_method" 
                                name="payment_method" 
                                x-model="form.payment_method"
                                class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                            >
                                <option value="card">Credit/Debit Card</option>
                                <option value="bank_transfer">Bank Transfer</option>
                                <option value="wallet">Digital Wallet</option>
                            </select>
                        </div>

                        <div>
                            <label for="description" class="block text-sm font-medium text-gray-700 mb-1">Description (Optional)</label>
                            <textarea 
                                id="description" 
                                name="description" 
                                x-model="form.description"
                                rows="3"
                                class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                                placeholder="Payment description..."
                            ></textarea>
                        </div>
                    </div>

                    <!-- Submit Button -->
                    <button 
                        type="submit" 
                        :disabled="loading"
                        class="w-full bg-blue-600 text-white py-3 px-4 rounded-md hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-offset-2 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
                    >
                        <span x-show="!loading">Process Payment</span>
                        <span x-show="loading" class="flex items-center justify-center">
                            <svg class="animate-spin -ml-1 mr-3 h-5 w-5 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                            </svg>
                            Processing...
                        </span>
                    </button>
                </form>

                <!-- Success Message -->
                <div x-show="success" class="mt-4 p-4 bg-green-50 border border-green-200 rounded-md">
                    <div class="flex">
                        <div class="flex-shrink-0">
                            <svg class="h-5 w-5 text-green-400" viewBox="0 0 20 20" fill="currentColor">
                                <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clip-rule="evenodd" />
                            </svg>
                        </div>
                        <div class="ml-3">
                            <h3 class="text-sm font-medium text-green-800">Payment Created Successfully!</h3>
                            <div class="mt-2 text-sm text-green-700">
                                <p>Transaction ID: <span x-text="transactionId" class="font-mono"></span></p>
                                <p>Amount: <span x-text="amount" class="font-semibold"></span> <span x-text="currency"></span></p>
                            </div>
                            <div class="mt-4">
                                <button 
                                    @click="processPayment"
                                    :disabled="processing"
                                    class="bg-green-600 text-white px-4 py-2 rounded-md hover:bg-green-700 disabled:opacity-50 disabled:cursor-not-allowed"
                                >
                                    <span x-show="!processing">Process Payment</span>
                                    <span x-show="processing">Processing...</span>
                                </button>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Error Message -->
                <div x-show="error" class="mt-4 p-4 bg-red-50 border border-red-200 rounded-md">
                    <div class="flex">
                        <div class="flex-shrink-0">
                            <svg class="h-5 w-5 text-red-400" viewBox="0 0 20 20" fill="currentColor">
                                <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clip-rule="evenodd" />
                            </svg>
                        </div>
                        <div class="ml-3">
                            <h3 class="text-sm font-medium text-red-800">Error</h3>
                            <div class="mt-2 text-sm text-red-700">
                                <p x-text="errorMessage"></p>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <script>
        function paymentForm() {
            return {
                form: {
                    name: '',
                    email: '',
                    amount: '',
                    currency: '',
                    payment_method: 'card',
                    description: ''
                },
                errors: {},
                loading: false,
                processing: false,
                success: false,
                error: false,
                errorMessage: '',
                transactionId: '',
                amount: '',
                currency: '',

                async submitPayment() {
                    this.loading = true;
                    this.error = false;
                    this.success = false;
                    this.errors = {};

                    try {
                        const response = await fetch('/api/payments', {
                            method: 'POST',
                            headers: {
                                'Content-Type': 'application/json',
                                'X-CSRF-TOKEN': document.querySelector('meta[name="csrf-token"]').getAttribute('content')
                            },
                            body: JSON.stringify(this.form)
                        });

                        const data = await response.json();

                        if (response.ok) {
                            this.success = true;
                            this.transactionId = data.data.transaction_id;
                            this.amount = data.data.amount;
                            this.currency = data.data.currency;
                        } else {
                            this.error = true;
                            this.errorMessage = data.message || 'An error occurred';
                            if (data.errors) {
                                this.errors = data.errors;
                            }
                        }
                    } catch (err) {
                        this.error = true;
                        this.errorMessage = 'Network error occurred';
                    } finally {
                        this.loading = false;
                    }
                },

                async processPayment() {
                    this.processing = true;
                    this.error = false;

                    try {
                        const response = await fetch('/api/payments/process', {
                            method: 'POST',
                            headers: {
                                'Content-Type': 'application/json',
                                'X-CSRF-TOKEN': document.querySelector('meta[name="csrf-token"]').getAttribute('content')
                            },
                            body: JSON.stringify({
                                transaction_id: this.transactionId
                            })
                        });

                        const data = await response.json();

                        if (response.ok && data.data.status === 'completed') {
                            window.location.href = '/payment/success';
                        } else {
                            window.location.href = '/payment/failed';
                        }
                    } catch (err) {
                        this.error = true;
                        this.errorMessage = 'Payment processing failed';
                    } finally {
                        this.processing = false;
                    }
                }
            }
        }
    </script>
</body>
</html> 