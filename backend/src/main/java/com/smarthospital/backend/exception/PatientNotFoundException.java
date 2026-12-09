package com.smarthospital.backend.exception;

/**
 * Thrown when a patient lookup by id or email returns no result.
 */
public class PatientNotFoundException extends SmartHospitalException {

    public PatientNotFoundException(Long id) {
        super("Patient not found with id: " + id);
    }

    public PatientNotFoundException(String email) {
        super("Patient not found with email: " + email);
    }
}
