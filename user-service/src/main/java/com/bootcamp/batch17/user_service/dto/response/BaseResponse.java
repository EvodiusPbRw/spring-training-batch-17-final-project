package com.bootcamp.batch17.user_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BaseResponse<T> {
    @Builder.Default
    private UUID reqId = UUID.randomUUID();
    @Builder.Default
    private String status = "T";
    @Builder.Default
    private String message = "Success";
    private T data;

    public static <T> BaseResponse<T> success(T data){
        return BaseResponse.<T>builder()
                .data(data)
                .build();
    }

    public static <T> BaseResponse<T> success(String message, T data){
        return BaseResponse.<T>builder()
                .data(data)
                .message(message)
                .build();
    }

    public static <T> BaseResponse<T> error(T data){
        return BaseResponse.<T>builder()
                .data(data)
                .status("F")
                .message("Error")
                .build();
    }

    public static <T> BaseResponse<T> error(String message, T data){
        return BaseResponse.<T>builder()
                .message(message)
                .data(data)
                .status("F")
                .build();
    }
}
