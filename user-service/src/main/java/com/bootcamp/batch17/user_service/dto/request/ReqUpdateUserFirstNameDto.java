package com.bootcamp.batch17.user_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReqUpdateUserFirstNameDto {
    @NotBlank(message = "First name wajib diisi!")
    private String firstName;
}
