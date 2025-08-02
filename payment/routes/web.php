<?php

use App\Http\Controllers\PaymentController;
use Illuminate\Support\Facades\Route;

Route::get('/', function () {
    return view('welcome');
});

// Payment form routes
Route::get('payment', [PaymentController::class, 'showPaymentForm'])->name('payment.form');

// Legacy callback route for backward compatibility
Route::post('payment/callback', [PaymentController::class, 'callback'])->name('payment.callback.legacy');

// Payment result pages
Route::get('payment/success', function () {
    return view('payment.success');
})->name('payment.success');

Route::get('payment/failed', function () {
    return view('payment.failed');
})->name('payment.failed');
