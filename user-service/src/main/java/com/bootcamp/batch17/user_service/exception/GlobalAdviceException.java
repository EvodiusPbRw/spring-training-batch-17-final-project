package com.bootcamp.batch17.user_service.exception;

import com.bootcamp.batch17.user_service.dto.response.BaseResponse;
import com.bootcamp.batch17.user_service.util.ResponseUtil;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.ArrayList;

@ControllerAdvice // annotation untuk membuat class yang bisa menangani exception secara global
public class GlobalAdviceException {
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<BaseResponse<Object>> handleBadRequest(BadRequestException exception){
        // status F
        // message = exception.getMessage()

//        BaseResponse<Object> response = new BaseResponse<>();
//        response.setStatus("F");
//        response.setMessage(exception.getMessage());
//        response.setData(null);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(BaseResponse.error(exception.getMessage(), null));
    }

    @ExceptionHandler(DataNotFoundException.class)
    public ResponseEntity<BaseResponse<Object>> handleNotFound(DataNotFoundException exception){
//        BaseResponse<Object> response = new BaseResponse<>();
//        response.setStatus("F");
//        response.setMessage(exception.getMessage());
//        response.setData(null);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ResponseUtil.error(exception.getMessage(), null));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponse<Object>> handleMethodArgumentNotValid(MethodArgumentNotValidException exception){
        ArrayList<String> errorMessages = new ArrayList<>();
        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errorMessages.add(error.getDefaultMessage()));
//        BaseResponse<Object> response = new BaseResponse<>();
//        response.setStatus("F");
//        response.setMessage("Validation error");
//        response.setData(errorMessages);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ResponseUtil.error("Validation error", errorMessages));
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<BaseResponse<Object>> handleFeignException(FeignException exception) {
        // exception buat feign kalo perlu

        BaseResponse<Object> response = new BaseResponse<>();
        response.setStatus("F");
        String message;
        HttpStatus status;

        if (exception.status() == 404) {
            message = "Pokemon tidak ditemukan";
            status = HttpStatus.NOT_FOUND;

        } else if (exception.status() == 400) {
            message = "Request ke external API tidak valid";
            status = HttpStatus.BAD_REQUEST;

        } else if (exception.status() == 500) {
            message = "External API sedang bermasalah";
            status = HttpStatus.SERVICE_UNAVAILABLE;

        } else {
            message = "Terjadi kesalahan pada external service";
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        response.setMessage(message);
        return ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<BaseResponse<Object>> handleUnauthorized(UnauthorizedException exception){
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(BaseResponse.error(exception.getMessage(), null));
    }
}
