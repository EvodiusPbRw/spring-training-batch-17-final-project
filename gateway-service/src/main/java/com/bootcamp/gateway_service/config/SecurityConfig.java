package com.bootcamp.gateway_service.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                // Nonaktifkan CSRF (stateless API)
                .csrf(ServerHttpSecurity.CsrfSpec::disable)

                // Nonaktifkan HTTP Basic (pakai JWT)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)

                // Nonaktifkan form login default
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)

                // Nonaktifkan logout default (kelola sendiri)
                .logout(ServerHttpSecurity.LogoutSpec::disable)

                // Konfigurasi endpoint authorization
                .authorizeExchange(exchanges -> exchanges
                        // public endpoint
                        .pathMatchers(
                                "/gateway/actuator/**",
                                "/gateway/user-service/api/auth/login",
                                "/gateway/user-service/api/auth/register"
                        ).permitAll()

//                        // kalo mau set end point yang butuh token
//                        .pathMatchers(
//                                "/gateway/user-service/api/users/**",
//                                "/gateway/pokemon-service/api/**"
//                        ).authenticated()

                        .anyExchange().authenticated()
                )

                // sebelum proses autentikasi Spring Security
                .addFilterBefore(jwtAuthenticationFilter, SecurityWebFiltersOrder.AUTHENTICATION)

                .build();
    }
}
