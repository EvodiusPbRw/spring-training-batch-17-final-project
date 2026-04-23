package com.bootcamp.batch17.user_service.service;


import com.bootcamp.batch17.user_service.dto.request.ReqCreateUserDto;
import com.bootcamp.batch17.user_service.dto.request.ReqLoginDto;
import com.bootcamp.batch17.user_service.dto.request.ReqUpdateUserFirstNameDto;
import com.bootcamp.batch17.user_service.dto.response.BaseResponse;
import com.bootcamp.batch17.user_service.dto.response.ResCreateUserDto;
import com.bootcamp.batch17.user_service.dto.response.ResDetailUserDto;
import com.bootcamp.batch17.user_service.dto.response.ResLoginDto;
import com.bootcamp.batch17.user_service.entity.UserEntity;

import java.util.List;

public interface UserService {
    UserEntity createUser(ReqCreateUserDto request);
    ResCreateUserDto getUserById(Long id);
    List<ResCreateUserDto> getByFirstName(String firstName);
    void deleteById(Long id);
    BaseResponse<ResCreateUserDto> updateById(Long id, ReqUpdateUserFirstNameDto request);
    ResLoginDto loginUser(ReqLoginDto req);
    ResDetailUserDto detailUser();
}
