package com.bootcamp.batch17.user_service.controller;

import com.bootcamp.batch17.user_service.dto.request.ReqUpdateUserFirstNameDto;
import com.bootcamp.batch17.user_service.dto.response.BaseResponse;
import com.bootcamp.batch17.user_service.dto.response.ResCreateUserDto;
import com.bootcamp.batch17.user_service.dto.response.ResDetailUserDto;
import com.bootcamp.batch17.user_service.service.UserService;
import org.hibernate.mapping.Any;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<ResCreateUserDto>> getUserById (
            @PathVariable Long id
    ) {
        ResCreateUserDto respCreateUser = userService.getUserById(id);
        BaseResponse<ResCreateUserDto> response = new BaseResponse<>();
        response.setMessage("Success get user by id");
        response.setData(respCreateUser);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<BaseResponse<List<ResCreateUserDto>>> getByFirstName(
            @RequestParam String firstName
    ){
        List<ResCreateUserDto> userList = userService.getByFirstName(firstName);
        BaseResponse<List<ResCreateUserDto>> response = new BaseResponse<>();
        response.setMessage("Success get user by firstname");
        response.setData(userList);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<BaseResponse<Any>> deleteById(
            @PathVariable Long id
    ){
        userService.deleteById(id);
        return ResponseEntity.ok(new BaseResponse<>());
    }

    @PutMapping("/{id}")
    public ResponseEntity<BaseResponse<ResCreateUserDto>> updateById(
            @PathVariable Long id,
            @RequestBody ReqUpdateUserFirstNameDto request
    ){
        BaseResponse<ResCreateUserDto> response = userService.updateById(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/detail")
    public ResponseEntity<BaseResponse<ResDetailUserDto>> detailUser(){
        return ResponseEntity.ok(
                BaseResponse.success(userService.detailUser())
        );
    }
}
