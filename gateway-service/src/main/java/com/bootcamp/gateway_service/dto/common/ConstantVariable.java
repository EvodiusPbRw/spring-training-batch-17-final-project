package com.bootcamp.gateway_service.dto.common;

import java.util.List;

public class ConstantVariable {
    public static final List<String> PUBLIC_ENDPOINT_JWT = List.of(
            "/api/auth/login",
            "/api/auth/register",
            "/actuator",
            "/ws"
    );
}
