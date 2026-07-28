package com.bootcamp.gateway_service.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.List;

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
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // Konfigurasi endpoint authorization
                .authorizeExchange(exchanges -> exchanges
                        // public endpoint
                        .pathMatchers(
                                "/gateway/actuator/**",
                                "/gateway/user-service/api/auth/login",
                                "/gateway/user-service/api/auth/register"
                        ).permitAll()

                        .pathMatchers("/gateway/chat-service/ws/**").permitAll()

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

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // Allowed origins — ganti sesuai frontend kamu
        config.setAllowedOriginPatterns(List.of(
                "http://localhost:*"
        ));

        // Allowed HTTP methods
        config.setAllowedMethods(List.of(
                "GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"
        ));

        // Allowed headers — termasuk Authorization untuk JWT
        config.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type",
                "Accept",
                "Origin",
                "X-Requested-With"
        ));

        config.setExposedHeaders(List.of(
                "Authorization"
        ));

        // Izinkan credentials (cookie/auth header)
        config.setAllowCredentials(true);

        // Cache preflight response selama 1 jam
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
