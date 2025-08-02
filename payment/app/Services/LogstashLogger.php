<?php

namespace App\Services;

use Monolog\Formatter\LogstashFormatter;
use Monolog\Handler\SocketHandler;
use Monolog\Logger;
use Psr\Log\LoggerInterface;
use Illuminate\Http\Request;

class LogstashLogger
{

    /**
     * @param array $config
     * @return LoggerInterface
     */
    public function __invoke(array $config): LoggerInterface
    {
        $handler = new SocketHandler("udp://{$config['host']}:{$config['port']}");
        $handler->setFormatter(new LogstashFormatter(config('app.name')));

        $logger = new Logger('logstash.main', [$handler]);

        // Add trace ID to all log entries if available
        $logger->pushProcessor(function ($record) {
            $request = app(Request::class);
            if ($request && $request->attributes->has('trace_id')) {
                $record['extra']['trace_id'] = $request->attributes->get('trace_id');
            }
            return $record;
        });

        return $logger;
    }
}
