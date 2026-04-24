package com.djaka.sporteventtracker.common;

public record RestApiErrorResponse(String code, String message) {

    public static RestApiErrorResponse fromDomainException(DomainException exception) {
        return new RestApiErrorResponse(exception.getErrorCode(), exception.getMessage());
    }

    public static RestApiErrorResponse unknownException() {
        return new RestApiErrorResponse("unknown", "Internal server error has occurred.");
    }

}
