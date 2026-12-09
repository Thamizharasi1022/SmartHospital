package com.smarthospital.backend.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Uniform error envelope returned by GlobalExceptionHandler for every
 * non-2xx response.
 *
 * Shape:
 * {
 *   "timestamp": "2026-09-26T10:15:30",
 *   "status": 404,
 *   "error": "Not Found",
 *   "message": "Doctor not found with id: 99",
 *   "path": "/api/appointments",
 *   "fieldErrors": []          // populated only for @Valid failures
 * }
 */
public class ErrorResponse {

    private LocalDateTime    timestamp;
    private int              status;
    private String           error;
    private String           message;
    private String           path;
    private List<FieldError> fieldErrors;

    // ----------------------------------------------------------------
    // Constructors
    // ----------------------------------------------------------------

    public ErrorResponse() {}

    /** Used for single-message errors (404, 409, 400 domain errors). */
    public ErrorResponse(int status, String error, String message, String path) {
        this.timestamp   = LocalDateTime.now();
        this.status      = status;
        this.error       = error;
        this.message     = message;
        this.path        = path;
        this.fieldErrors = List.of();
    }

    /** Used for @Valid validation failures (400 with per-field detail). */
    public ErrorResponse(int status, String error, String message,
                         String path, List<FieldError> fieldErrors) {
        this.timestamp   = LocalDateTime.now();
        this.status      = status;
        this.error       = error;
        this.message     = message;
        this.path        = path;
        this.fieldErrors = fieldErrors != null ? fieldErrors : List.of();
    }

    // ----------------------------------------------------------------
    // Nested DTO for per-field validation errors
    // ----------------------------------------------------------------

    public static class FieldError {
        private String field;
        private String message;

        public FieldError(String field, String message) {
            this.field   = field;
            this.message = message;
        }

        public String getField()               { return field; }
        public void   setField(String v)        { this.field = v; }
        public String getMessage()             { return message; }
        public void   setMessage(String v)      { this.message = v; }
    }

    // ----------------------------------------------------------------
    // Getters and Setters
    // ----------------------------------------------------------------

    public LocalDateTime getTimestamp()              { return timestamp; }
    public void setTimestamp(LocalDateTime v)         { this.timestamp = v; }

    public int getStatus()                           { return status; }
    public void setStatus(int v)                     { this.status = v; }

    public String getError()                         { return error; }
    public void setError(String v)                   { this.error = v; }

    public String getMessage()                       { return message; }
    public void setMessage(String v)                 { this.message = v; }

    public String getPath()                          { return path; }
    public void setPath(String v)                    { this.path = v; }

    public List<FieldError> getFieldErrors()         { return fieldErrors; }
    public void setFieldErrors(List<FieldError> v)   { this.fieldErrors = v; }
}
