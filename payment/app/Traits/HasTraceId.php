<?php

namespace App\Traits;

use Illuminate\Http\Request;

trait HasTraceId
{
    /**
     * Get the trace ID from the current request
     *
     * @return string|null
     */
    protected function getTraceId(): ?string
    {
        $request = app(Request::class);
        return $request ? $request->attributes->get('trace_id') : null;
    }

    /**
     * Log with trace ID included
     *
     * @param string $level
     * @param string $message
     * @param array $context
     * @return void
     */
    protected function logWithTraceId(string $level, string $message, array $context = []): void
    {
        $traceId = $this->getTraceId();
        if ($traceId) {
            $context['trace_id'] = $traceId;
        }

        logger()->log($level, $message, $context);
    }
}
