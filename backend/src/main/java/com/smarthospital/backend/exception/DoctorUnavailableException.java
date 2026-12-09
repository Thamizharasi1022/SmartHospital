package com.smarthospital.backend.exception;

/**
 * Thrown when an appointment is requested for a doctor
 * whose available flag is false.
 */
public class DoctorUnavailableException extends SmartHospitalException {

    public DoctorUnavailableException(Long doctorId) {
        super("Doctor with id " + doctorId + " is currently unavailable for appointments.");
    }
}
