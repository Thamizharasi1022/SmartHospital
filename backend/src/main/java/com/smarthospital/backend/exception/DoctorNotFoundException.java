package com.smarthospital.backend.exception;

/**
 * Thrown when a doctor lookup by id returns no result.
 */
public class DoctorNotFoundException extends SmartHospitalException {

    public DoctorNotFoundException(Long id) {
        super("Doctor not found with id: " + id);
    }
}
