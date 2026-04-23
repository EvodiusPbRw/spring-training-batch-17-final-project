package com.bootcamp.batch17.user_service.dto.response;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ResDetailUserDto {
    private String email;

    private String firstName;

    private String lastName;

    private String phoneNumber;
}
