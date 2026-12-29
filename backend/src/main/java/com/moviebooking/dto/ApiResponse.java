package com.moviebooking.dto;

import java.util.Map;

public class ApiResponse<T> {
    private final boolean success;
    private final String message;
    private final T data;
    private final Map<String, String> errors;

    public ApiResponse(boolean success, String message, T data, Map<String, String> errors) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.errors = errors == null ? Map.of() : Map.copyOf(errors);
    }

    // Success response factory method
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data, Map.of());
    }

    // Error response factory method
    public static <T> ApiResponse<T> error(String message, Map<String, String> errors) {
        return new ApiResponse<>(false, message, null, errors);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
