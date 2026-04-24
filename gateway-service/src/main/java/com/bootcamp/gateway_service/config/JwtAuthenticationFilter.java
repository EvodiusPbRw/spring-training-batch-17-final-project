package com.bootcamp.gateway_service.config;

import com.bootcamp.gateway_service.dto.common.ConstantVariable;
import com.bootcamp.gateway_service.dto.response.BaseResponse;
import com.bootcamp.gateway_service.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.SerializationUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
@Slf4j
public class JwtAuthenticationFilter implements WebFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper mapper;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        log.info(path);

        // tanpa auth
        if (isPublicEndpoint(path)) {
            return chain.filter(exchange);
        }

        // Ambil header Authorization
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return unauthorizedResponse(exchange, "Missing or invalid Authorization header");
        }

        // ekstrak token
        String token = authHeader.substring(7);

        // Validasi token
        if (!jwtUtil.validateToken(token)) {
            return unauthorizedResponse(exchange, "Invalid or expired token");
        }

        // Extract user info
        String email = jwtUtil.extractEmail(token);
        Long userId = jwtUtil.extractUserId(token);

        // Tambahkan header untuk downstream
        ServerHttpRequest mutatedRequest = request.mutate()
                .header("X-User-Email", email)
                .header("X-User-Id", String.valueOf(userId))
                .build();

//        return chain.filter(exchange.mutate().request(mutatedRequest).build());
        // Buat authentication object untuk Spring Security
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                email,
                null,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))  // ← Wajib!
        );


        // Lanjutkan request dengan authentication context
        return chain.filter(exchange.mutate().request(mutatedRequest).build())
                .contextWrite(ReactiveSecurityContextHolder.withAuthentication(authentication));
    }

    private boolean isPublicEndpoint(String path) {
        return ConstantVariable.PUBLIC_ENDPOINT_JWT.stream()
                .anyMatch(path::contains);
    }

    private Mono<Void> unauthorizedResponse(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        // Buat BaseResponse untuk error
//        BaseResponse<Void> errorResponse = BaseResponse.<Void>builder()
//                .status("F")
//                .message(message)
//                .build();


        try{
            String json = mapper.writeValueAsString(BaseResponse.error(message, null));
            DataBuffer buffer = response.bufferFactory().wrap(json.getBytes());
            return response.writeWith(Mono.just(buffer));
        } catch (Exception e){
            // Fallback jika error serialisasi
            String fallback = "{\"status\":\"F\",\"message\":\"" + message + "\"}";
            DataBuffer buffer = response.bufferFactory().wrap(fallback.getBytes());
            return response.writeWith(Mono.just(buffer));
        }
    }
}
