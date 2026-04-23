package com.bootcamp.batch17.user_service.util;


import com.bootcamp.batch17.user_service.dto.response.BaseResponse;

public class ResponseUtil {
    public static <T> BaseResponse<T> success(T data){
        BaseResponse<T> response = new BaseResponse<>();
        response.setData(data);
        response.setStatus("T");
        return response;
    }

    public static <T> BaseResponse<T> success(String message, T data){
        BaseResponse<T> response = new BaseResponse<>();
        response.setData(data);
        response.setStatus("T");
        response.setMessage(message);
        return response;
    }

    public static <T> BaseResponse<T> error(T data){
        BaseResponse<T> response = new BaseResponse<>();
        response.setMessage("Error");
        response.setData(data);
        response.setStatus("F");
        return response;
    }

    public static <T> BaseResponse<T> error(String message, T data){
        BaseResponse<T> response = new BaseResponse<>();
        response.setMessage(message);
        response.setData(data);
        response.setStatus("F");
        return response;
    }
}
