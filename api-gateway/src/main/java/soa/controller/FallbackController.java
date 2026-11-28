package soa.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Circuit breaker fallback endpoint.
 * When Resilience4j opens the circuit for a downstream service, Spring Cloud
 * Gateway redirects to forward:/fallback and this controller responds with
 * a human-readable 503 JSON body instead of a connection-refused error.
 *
 * Handles all HTTP methods (GET, POST, PUT, DELETE, …) via @RequestMapping
 * without a method attribute.
 */
@RestController
public class FallbackController {

    @RequestMapping("/fallback")
    public Mono<ResponseEntity<Map<String, Object>>> fallback(ServerWebExchange exchange) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status",    503);
        body.put("error",     "Service Unavailable");
        body.put("message",   "The downstream service is temporarily unavailable. "
                             + "Circuit breaker is open. Please retry in a few seconds.");
        body.put("path",      exchange.getRequest().getPath().value());
        body.put("timestamp", LocalDateTime.now().toString());

        return Mono.just(ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(body));
    }
}
