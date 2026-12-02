package com.loan.loan_management.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.loan.loan_management.util.StatusCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiResponse<T> {

    private StatusCode status;
    private String message;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String code;
    private T data;

    public static <T> ApiResponse<T> success(final T data, final String message) {
        return ApiResponse.<T>builder()
                .status(StatusCode.SUCCESS)
                .message(message != null ? message : "Success")
                .data(data)
                .build();
    }
}

