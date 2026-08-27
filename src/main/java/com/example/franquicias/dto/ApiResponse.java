package com.example.franquicias.dto;

public record ApiResponse<T>(Header header, T body) {

    public static ApiResponse<Void> success(String message) {
        return new ApiResponse<>(new Header(200, message), null);
    }

    public record Header(int responseCode, String responseMessage) {
    }
}
