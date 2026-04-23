package com.bootcamp.batch17.user_service.dto.request;

import lombok.Data;

@Data
public class ReqLoginDto {
    private String email;
    private String password;
}
