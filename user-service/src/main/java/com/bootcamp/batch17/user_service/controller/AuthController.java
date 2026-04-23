package com.bootcamp.batch17.user_service.controller;

import com.bootcamp.batch17.user_service.dto.request.ReqCreateUserDto;
import com.bootcamp.batch17.user_service.dto.request.ReqLoginDto;
import com.bootcamp.batch17.user_service.dto.response.BaseResponse;
import com.bootcamp.batch17.user_service.dto.response.ResCreateUserDto;
import com.bootcamp.batch17.user_service.dto.response.ResLoginDto;
import com.bootcamp.batch17.user_service.entity.UserEntity;
import com.bootcamp.batch17.user_service.service.UserService;
import com.bootcamp.batch17.user_service.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final JwtUtil jwtUtil;
    private final UserService userService;

    // Register (password disimpan plain text atau sederhana)
    @PostMapping("/register")
    public ResponseEntity<BaseResponse<ResCreateUserDto>> createUser(
            @Valid @RequestBody ReqCreateUserDto request
    ) {
        UserEntity user = userService.createUser(request);

        BaseResponse<ResCreateUserDto> response = new BaseResponse<>();
        response.setData(new ResCreateUserDto(
                user.getFirstName() + " " + user.getLastName()
        ));
        return ResponseEntity.ok(response);
    }

    // Login (manual cek password)
    @PostMapping("/login")
    public ResponseEntity<BaseResponse<ResLoginDto>> login(@RequestBody ReqLoginDto request) {
        return ResponseEntity.ok(BaseResponse.success(userService.loginUser(request)));
    }
}
