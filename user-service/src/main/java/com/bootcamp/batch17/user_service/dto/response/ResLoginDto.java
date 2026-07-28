package com.bootcamp.batch17.user_service.dto.response;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class ResLoginDto {
    private String token;
    private String email;
    private String sessionId;
}
