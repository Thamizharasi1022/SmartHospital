package com.smarthospital.backend.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public class BookingRequest {

    @NotNull(message = "Patient id is required")
    private Long patientId;

    @NotNull(message = "Doctor id is required")
    private Long doctorId;

    @NotNull(message = "Appointment date is required")
    @FutureOrPresent(
            message = "Appointment date must be today or in the future"
    )
    private LocalDate appointmentDate;

    @NotBlank(message = "Session is required")
    private String session;

    private LocalTime appointmentTime;

    private String reason;

    public BookingRequest() {
    }

    /*
     * New constructor
     * Used by the new Morning / Evening booking system
     */
    public BookingRequest(
            Long patientId,
            Long doctorId,
            LocalDate appointmentDate,
            String session,
            LocalTime appointmentTime,
            String reason) {

        this.patientId = patientId;
        this.doctorId = doctorId;
        this.appointmentDate = appointmentDate;
        this.session = session;
        this.appointmentTime = appointmentTime;
        this.reason = reason;
    }

    /*
     * Old constructor
     * Kept so existing tests continue to compile.
     *
     * Old appointment-time based code can still create
     * BookingRequest objects.
     */
    public BookingRequest(
            Long patientId,
            Long doctorId,
            LocalDate appointmentDate,
            LocalTime appointmentTime,
            String reason) {

        this.patientId = patientId;
        this.doctorId = doctorId;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.reason = reason;

        /*
         * Default session for old tests.
         *
         * If the old appointment time is before 12 PM,
         * consider it MORNING.
         *
         * Otherwise consider it EVENING.
         */
        if (appointmentTime != null
                && appointmentTime.isBefore(LocalTime.NOON)) {

            this.session = "MORNING";

        } else {

            this.session = "EVENING";
        }
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(
            LocalDate appointmentDate) {

        this.appointmentDate = appointmentDate;
    }

    public String getSession() {
        return session;
    }

    public void setSession(String session) {
        this.session = session;
    }

    public LocalTime getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(
            LocalTime appointmentTime) {

        this.appointmentTime = appointmentTime;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}