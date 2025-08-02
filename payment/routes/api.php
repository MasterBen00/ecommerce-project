<?php

use App\Http\Controllers\PaymentController;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Route;

/*
|--------------------------------------------------------------------------
| API Routes
|--------------------------------------------------------------------------
|
| Here is where you can register API routes for your application. These
| routes are loaded by the RouteServiceProvider and all of them will
| be assigned to the "api" middleware group. Make something great!
|
*/

Route::middleware('auth:sanctum')->get('/user', function (Request $request) {
    return $request->user();
});

// Payment API routes
Route::prefix('payments')->group(function () {
    Route::post('/', [PaymentController::class, 'payment'])->name('api.payment.create');
    Route::post('/process', [PaymentController::class, 'processPayment'])->name('api.payment.process');
    Route::post('/callback', [PaymentController::class, 'callback'])->name('api.payment.callback');
    Route::get('/status', [PaymentController::class, 'getPaymentStatus'])->name('api.payment.status');
    Route::get('/stats', [PaymentController::class, 'getStats'])->name('api.payment.stats');
});
