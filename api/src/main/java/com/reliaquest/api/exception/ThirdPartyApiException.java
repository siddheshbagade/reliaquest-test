package com.reliaquest.api.exception;

import lombok.Getter;
import org.springframework.http.HttpStatusCode;

@Getter
public class ThirdPartyApiException extends RuntimeException {
    private final HttpStatusCode statusCode;
    private final String responseBody;

    public ThirdPartyApiException(String message, HttpStatusCode statusCode, String responseBody, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }
}
