package com.smarthospital.backend.exception;

import java.time.LocalDate;

/**
 * Thrown when an appointment is requested for a date that is in the past.
 */
public class InvalidAppointmentDateException extends SmartHospitalException {

    public InvalidAppointmentDateException(LocalDate date) {
        super("Appointment date " + date + " is in the past. Please select today or a future date.");
    }
}
