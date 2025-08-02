package com.sajal.invertory_service.infrastructure.adapter.in.web.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Custom API response wrapper for standardizing all API responses.
 * This follows the specification in the documentation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomApiResponse<T> {

    @JsonProperty("status")
    private String status;

    @JsonProperty("data")
    private T data;

    @JsonProperty("error")
    private String error;

    /**
     * Creates a successful response with data.
     * 
     * @param data the response data
     * @param <T> the type of data
     * @return success response
     */
    public static <T> CustomApiResponse<T> success(T data) {
        return new CustomApiResponse<>("SUCCESS", data, null);
    }

    /**
     * Creates an error response with error message.
     * 
     * @param errorMessage the error message
     * @param <T> the type of data
     * @return error response
     */
    public static <T> CustomApiResponse<T> error(String errorMessage) {
        return new CustomApiResponse<>("ERROR", null, errorMessage);
    }

    /**
     * Creates a successful response without data.
     * 
     * @param <T> the type of data
     * @return success response
     */
    public static <T> CustomApiResponse<T> success() {
        return new CustomApiResponse<>("SUCCESS", null, null);
    }
}
