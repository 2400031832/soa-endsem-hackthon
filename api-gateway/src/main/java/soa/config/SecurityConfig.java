package soa.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * Reactive security configuration for the WebFlux gateway.
 *
 * All authentication is delegated to JwtGlobalFilter (a lower-level
 * GlobalFilter that runs before routing). Spring Security is set to
 * permit all exchanges so it does not double-block with its own 401.
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain filterChain(ServerHttpSecurity http) {
        return http
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
            .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
            .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
            // All real auth enforcement is in JwtGlobalFilter
            .authorizeExchange(auth -> auth.anyExchange().permitAll())
            .build();
    }
}
