package com.bootcamp.batch17.user_service.dto.message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RedisSessionMessage {
    private Long id;
    private String name;
    private String email;
}
