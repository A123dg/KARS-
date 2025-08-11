package com.example.BusCompany.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
public enum ErrorCode {
    // 400 Bad Request
    INVALID_REQUEST(400, "Invalid request", HttpStatus.BAD_REQUEST),
    VALIDATION_ERROR(400, "Validation error", HttpStatus.BAD_REQUEST),
    MISSING_PARAMETER(400, "Missing required parameter", HttpStatus.BAD_REQUEST),

    // 401 Unauthorized
    UNAUTHORIZED(401, "Unauthorized", HttpStatus.UNAUTHORIZED),
    INVALID_CREDENTIALS(401, "Invalid credentials", HttpStatus.UNAUTHORIZED),
    JWT_EXPIRED(401, "JWT token expired", HttpStatus.UNAUTHORIZED),
    JWT_INVALID(401, "JWT token invalid", HttpStatus.UNAUTHORIZED),
    JWT_MISSING(401, "JWT token missing", HttpStatus.UNAUTHORIZED),

    // 403 Forbidden
    FORBIDDEN(403, "Forbidden", HttpStatus.FORBIDDEN),

    // 404 Not Found
    NOT_FOUND(404, "Resource not found", HttpStatus.NOT_FOUND),

    // 409 Conflict
    CONFLICT(409, "Conflict", HttpStatus.CONFLICT),

    // 422 Unprocessable Entity
    UNPROCESSABLE_ENTITY(422, "Unprocessable entity", HttpStatus.UNPROCESSABLE_ENTITY),

    // 500 Internal Server Error
    INTERNAL_SERVER_ERROR(500, "Internal server error", HttpStatus.INTERNAL_SERVER_ERROR),
    UNKNOWN_ERROR(500, "Unknown error", HttpStatus.INTERNAL_SERVER_ERROR);

    private final int status;
    private final String message;
    private final HttpStatusCode httpStatusCode;

    ErrorCode(int status, String message, HttpStatusCode httpStatusCode) {
        this.status = status;
        this.message = message;
        this.httpStatusCode = httpStatusCode;
    }



}
