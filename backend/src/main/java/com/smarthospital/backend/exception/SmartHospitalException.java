package com.smarthospital.backend.exception;

/**
 * Base unchecked exception for all Smart Hospital domain errors.
 *
 * All custom exceptions extend this so callers can either catch a
 * specific subtype or catch the base class to handle any domain error.
 */
public class SmartHospitalException extends RuntimeException {

    public SmartHospitalException(String message) {
        super(message);
    }

    public SmartHospitalException(String message, Throwable cause) {
        super(message, cause);
    }
}
