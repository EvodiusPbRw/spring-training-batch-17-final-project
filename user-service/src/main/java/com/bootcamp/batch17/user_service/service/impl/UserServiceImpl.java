package com.bootcamp.batch17.user_service.service.impl;

import com.bootcamp.batch17.user_service.dto.message.RedisSessionMessage;
import com.bootcamp.batch17.user_service.dto.request.ReqCreateUserDto;
import com.bootcamp.batch17.user_service.dto.request.ReqLoginDto;
import com.bootcamp.batch17.user_service.dto.request.ReqUpdateUserFirstNameDto;
import com.bootcamp.batch17.user_service.dto.response.BaseResponse;
import com.bootcamp.batch17.user_service.dto.response.ResCreateUserDto;
import com.bootcamp.batch17.user_service.dto.response.ResDetailUserDto;
import com.bootcamp.batch17.user_service.dto.response.ResLoginDto;
import com.bootcamp.batch17.user_service.entity.UserEntity;
import com.bootcamp.batch17.user_service.exception.BadRequestException;
import com.bootcamp.batch17.user_service.exception.DataNotFoundException;
import com.bootcamp.batch17.user_service.exception.UnauthorizedException;
import com.bootcamp.batch17.user_service.repository.UserRepository;
import com.bootcamp.batch17.user_service.service.UserService;
import com.bootcamp.batch17.user_service.util.JwtUtil;
import com.bootcamp.batch17.user_service.util.RedisKeyHelper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.InternalServerErrorException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final HttpServletRequest httpServletRequest;
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper mapper;
    private final RedisKeyHelper redisKeyHelper;

    @Override
    public UserEntity createUser(ReqCreateUserDto request) {
        if (userRepository.existsByEmail(request.getEmail())){
            throw new BadRequestException("Email sudah terdaftar");
        }
        UserEntity user = new UserEntity();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setPassword(request.getPassword());
        return userRepository.save(user);
    }

    @Override
    public ResCreateUserDto getUserById(Long id) {
        UserEntity user = userRepository.findById(id).orElseThrow(
                () -> new DataNotFoundException("User tidak ditemukan")
        );
        return new ResCreateUserDto(
                user.getFirstName() + " " + user.getLastName()
        );
    }

    @Override
    public List<ResCreateUserDto> getByFirstName(String firstName) {
        List<UserEntity> users = userRepository.findALlByFirstNameJPQL(firstName);
        List<ResCreateUserDto> listResponse = users.stream().map(  it ->
                new ResCreateUserDto(
                        it.getFirstName() + " " + it.getLastName()
                )
        ).toList();
        return listResponse;
    }

    @Override
    public void deleteById(Long id) {
        userRepository.findById(id).orElseThrow(
                () -> new DataNotFoundException("User tidak ditemukan")
        );

        userRepository.deleteById(id);
    }

    @Override
    public BaseResponse<ResCreateUserDto> updateById(Long id, ReqUpdateUserFirstNameDto request) {
        UserEntity user = userRepository.findById(id).orElseThrow(
                () -> new DataNotFoundException("Iser todal ditemukan")
        );

        user.setFirstName(request.getFirstName());
        userRepository.save(user);

        BaseResponse<ResCreateUserDto> response = new BaseResponse<ResCreateUserDto>();
        response.setData(new ResCreateUserDto(
                String.format("%s %s", user.getFirstName(), user.getLastName())
        ));

        return response;
    }

    @Override
    public ResLoginDto loginUser(ReqLoginDto req) {
        UserEntity user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.getPassword().equals(req.getPassword())) {
            throw new UnauthorizedException("Email atau password salah");
        }

        String sessionId = UUID.randomUUID().toString();

        RedisSessionMessage sessionData = new RedisSessionMessage(
                user.getId(),
                user.getFirstName(),
                user.getEmail()
        );

        try {
            String sessionJson = mapper.writeValueAsString(sessionData);

            String fullKey = redisKeyHelper.generateKey("auth:session", sessionId);
            stringRedisTemplate.opsForValue().set(
                    fullKey,
                    sessionJson,
                    Duration.ofHours(24)
            );
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize session data: {}", e.getMessage());
            throw new InternalServerErrorException("Internal Server Error");
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getId());

        return ResLoginDto.builder()
                .email(user.getEmail())
                .token(token)
                .sessionId(sessionId)
                .build();
    }

    @Override
    public ResDetailUserDto detailUser() {
        Long userId = Long.parseLong(
                httpServletRequest.getHeader("X-User-Id")
        );
        UserEntity user = userRepository.findById(userId).orElseThrow(
                () -> new DataNotFoundException("User not found")
        );
        return ResDetailUserDto.builder()
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phoneNumber(user.getPhoneNumber())
                .build();
    }
}
