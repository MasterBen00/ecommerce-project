<?php

namespace App\Http\Middleware;

use Closure;
use Illuminate\Http\Request;
use Illuminate\Support\Str;
use Symfony\Component\HttpFoundation\Response;

class TraceIdMiddleware
{
    /**
     * Handle an incoming request.
     *
     * @param  \Closure(\Illuminate\Http\Request): (\Symfony\Component\HttpFoundation\Response)  $next
     */
    public function handle(Request $request, Closure $next): Response
    {
        // Check for existing trace ID in headers
        $existingTraceId = $request->header('x-trace-id') ??
            $request->header('X-Trace-Id') ??
            $request->header('x-request-id') ??
            $request->header('trace-id');

        // Generate new trace ID if none exists
        $traceId = $existingTraceId ?? Str::uuid()->toString();

        // Set trace ID in request attributes for use throughout the request lifecycle
        $request->attributes->set('trace_id', $traceId);

        // Add trace ID to request headers for downstream services
        $request->headers->set('x-trace-id', $traceId);
        $request->headers->set('X-Trace-Id', $traceId);

        // Get the response
        $response = $next($request);

        // Add trace ID to response headers
        $response->headers->set('X-Trace-ID', $traceId);
        $response->headers->set('X-Trace-Id', $traceId);

        return $response;
    }
}
