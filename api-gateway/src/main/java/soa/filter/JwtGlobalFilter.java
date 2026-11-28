package soa.filter;

import soa.config.JwtUtil;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Runs fourth (order -100) — after InternalBlockFilter, CorrelationIdFilter, RateLimitFilter.
 *
 * Responsibilities:
 *  1. Skip JWT check for whitelisted public paths (register / login / refresh).
 *  2. For all other /api/** paths: extract and validate the Bearer token.
 *  3. On success: forward X-User-Id and X-User-Roles headers downstream.
 *     The Authorization header is ALSO forwarded so each service can
 *     independently re-validate (defense in depth).
 *  4. On failure: return a consistent JSON 401 — never HTML.
 */
@Component
public class JwtGlobalFilter implements GlobalFilter, Ordered {

    /** Paths that require NO authentication. */
    private static final Set<String> PUBLIC_PATHS = Set.of(
            "/api/auth/register",
            "/api/auth/login",
            "/api/auth/refresh"
    );

    /** Path prefixes that require NO authentication (fallback, actuator). */
    private static final List<String> PUBLIC_PREFIXES = List.of(
            "/fallback",
            "/actuator"
    );

    private final JwtUtil jwtUtil;

    public JwtGlobalFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public int getOrder() { return -100; }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().value();

        // ── Allow public paths ────────────────────────────────────────────────
        if (PUBLIC_PATHS.contains(path) ||
                PUBLIC_PREFIXES.stream().anyMatch(path::startsWith)) {
            return chain.filter(exchange);
        }

        // ── Extract Bearer token ──────────────────────────────────────────────
        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return reject(exchange, HttpStatus.UNAUTHORIZED,
                    "Missing or malformed Authorization header");
        }

        String token = authHeader.substring(7);

        // ── Validate JWT ──────────────────────────────────────────────────────
        JwtUtil.Claims claims;
        try {
            claims = jwtUtil.validate(token);
        } catch (Exception e) {
            return reject(exchange, HttpStatus.UNAUTHORIZED, e.getMessage());
        }

        // ── Mutate request: add forwarded identity headers ────────────────────
        ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                .header("X-User-Id",    claims.userId().toString())
                .header("X-User-Roles", String.join(",", claims.roles()))
                // Authorization header is kept so each service can re-validate
                .build();

        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private Mono<Void> reject(ServerWebExchange exchange, HttpStatus status, String message) {
        var response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);

        String body = String.format(
                "{\"status\":%d,\"error\":\"%s\",\"message\":\"%s\",\"path\":\"%s\",\"timestamp\":\"%s\"}",
                status.value(),
                status.getReasonPhrase(),
                sanitize(message),
                exchange.getRequest().getPath().value(),
                LocalDateTime.now()
        );

        DataBuffer buffer = response.bufferFactory()
                .wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    /** Prevents JSON injection from malformed token messages. */
    private String sanitize(String s) {
        return s == null ? "Authentication failed" : s.replace("\"", "'");
    }
}
