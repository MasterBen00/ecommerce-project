<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    /**
     * Run the migrations.
     */
    public function up(): void
    {
        Schema::create('payments', function (Blueprint $table) {
            $table->id();
            $table->string('transaction_id')->unique()->index();
            $table->foreignId('user_id')->nullable()->constrained()->onDelete('set null');
            $table->string('customer_name');
            $table->string('customer_email');
            $table->decimal('amount', 10, 2);
            $table->string('currency', 3);
            $table->string('payment_method')->nullable();
            $table->string('status')->default('pending'); // pending, processing, completed, failed, cancelled
            $table->text('description')->nullable();
            $table->json('metadata')->nullable(); // Store additional payment data
            $table->timestamp('processed_at')->nullable();
            $table->string('gateway_response')->nullable();
            $table->timestamps();

            $table->index(['status', 'created_at']);
            $table->index(['customer_email', 'created_at']);
        });
    }

    /**
     * Reverse the migrations.
     */
    public function down(): void
    {
        Schema::dropIfExists('payments');
    }
};
