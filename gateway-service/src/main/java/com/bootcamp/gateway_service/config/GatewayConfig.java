package com.bootcamp.gateway_service.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {
    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder){
        return builder.routes()
                .route("user-service", r -> r
                        .path("/gateway/user-service/**")
                        .filters(f -> {
                            f.rewritePath(
                                    "/gateway/user-service/(?<segment>.*)",
                                    "/user-service/${segment}"
                            );
                            return f;
                        })
                        .uri("lb://user-service")
                )
                .route("product-service", r -> r
                        .path("/gateway/product-service/**")
                        .filters(f -> {
                            f.rewritePath(
                                    "/gateway/product-service/(?<segment>.*)",
                                    "/product-service/${segment}"
                            );
                            return f;
                        })
                        .uri("lb://product-service")
                )
                .route("sse-service", r -> r
                        .path("/gateway/sse-service/**")
                        .filters(f -> {
                            f.rewritePath(
                                    "/gateway/sse-service/(?<segment>.*)",
                                    "/sse-service/${segment}"
                            );
                            return f;
                        })
                        .uri("lb://sse-service")
                )
                .route("chat-service-ws-sockjs", r -> r
                        .path("/gateway/chat-service/ws/**")
                        .filters(f -> f
                                .rewritePath("/gateway/chat-service/(?<segment>.*)", "/chat-service/${segment}")
                                .preserveHostHeader()
                        )
                        .uri("lb:ws://chat-service")
                )
                .route("chat-service-ws-native", r -> r
                        .path("/gateway/chat-service/ws-native/**")
                        .filters(f -> f
                                .rewritePath("/gateway/chat-service/(?<segment>.*)", "/chat-service/${segment}")
                                .preserveHostHeader()
                        )
                        .uri("lb:ws://chat-service")
                )
                .build();
    }
}
