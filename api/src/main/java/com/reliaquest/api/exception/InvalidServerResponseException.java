package com.reliaquest.api.exception;

import java.util.Set;
import lombok.Getter;

@Getter
public class InvalidServerResponseException extends RuntimeException {
    private final Set<String> missingFields;

    public InvalidServerResponseException(String message, Set<String> missingFields) {
        super(message);
        this.missingFields = missingFields;
    }
}
