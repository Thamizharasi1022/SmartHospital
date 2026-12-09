package com.smarthospital.backend.exception;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Thrown when a patient already has an active (BOOKED) appointment
 * with the same doctor at the same date and time.
 */
public class DuplicateAppointmentException extends SmartHospitalException {

    public DuplicateAppointmentException(Long patientId, Long doctorId,
                                         LocalDate date, LocalTime time) {
        super("Patient " + patientId + " already has an active appointment with doctor "
                + doctorId + " on " + date + " at " + time + ".");
    }
}
