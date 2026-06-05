package com.imipscanning.servermaintenance.common.service;

public record ServiceResult<T>(boolean success, String code, T value, String message) {
    public static <T> ServiceResult<T> success(T value) {
        return new ServiceResult<>(true, "success", value, "");
    }

    public static <T> ServiceResult<T> failure(String code, String message) {
        return new ServiceResult<>(false, code, null, message);
    }
}
