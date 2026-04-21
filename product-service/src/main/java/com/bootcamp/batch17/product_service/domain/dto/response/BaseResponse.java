package com.bootcamp.batch17.product_service.domain.dto.response;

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

    public static <T> BaseResponse<T> ok(T data) {
        return BaseResponse.<T>builder()
                .data(data)
                .build();
    }

    public static <T> BaseResponse<T> ok(String message, T data) {
        return BaseResponse.<T>builder()
                .message(message)
                .data(data)
                .build();
    }

    public static <T> BaseResponse<T> error(String message) {
        return BaseResponse.<T>builder()
                .status("F")
                .message(message)
                .build();
    }

    public static <T> BaseResponse<T> error(String message, T data){
        return BaseResponse.<T>builder()
            .status("F")
            .message(message)
            .data(data)
            .build();
    }
}
