package com.courier.exception;

import lombok.Getter;

@Getter
public class ServiceException extends RuntimeException {

    private final ErrorType errorType;

    public ServiceException(ErrorType errorType) {
        super(errorType.getMessage());
        this.errorType = errorType;
    }

    public ServiceException(ErrorType errorType, Object... args) {
        super(String.format(errorType.getMessage(), args));
        this.errorType = errorType;
    }
}
