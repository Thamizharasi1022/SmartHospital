package com.smarthospital.backend.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Outbound DTO for a single appointment — used on GET endpoints.
 *
 * Deliberately flat: no nested entity objects, no lazy-load risk,
 * no internal fields (password, createdAt) leaked to the client.
 */
public class AppointmentResponse {

    private Long   appointmentId;
    private Long   patientId;
    private String patientName;
    private Long   doctorId;
    private String doctorName;
    private String doctorSpecialization;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private String status;
    private String reason;

    // ----------------------------------------------------------------
    // Constructors
    // ----------------------------------------------------------------

    public AppointmentResponse() {}

    public AppointmentResponse(Long appointmentId, Long patientId, String patientName,
                                Long doctorId, String doctorName, String doctorSpecialization,
                                LocalDate appointmentDate, LocalTime appointmentTime,
                                String status, String reason) {
        this.appointmentId       = appointmentId;
        this.patientId           = patientId;
        this.patientName         = patientName;
        this.doctorId            = doctorId;
        this.doctorName          = doctorName;
        this.doctorSpecialization = doctorSpecialization;
        this.appointmentDate     = appointmentDate;
        this.appointmentTime     = appointmentTime;
        this.status              = status;
        this.reason              = reason;
    }

    // ----------------------------------------------------------------
    // Static factory — maps an Appointment entity to this DTO.
    // Kept here so controllers stay thin; no MapStruct dependency needed.
    // ----------------------------------------------------------------

    public static AppointmentResponse from(com.smarthospital.backend.entity.Appointment a) {
        return new AppointmentResponse(
                a.getId(),
                a.getPatient().getId(),
                a.getPatient().getName(),
                a.getDoctor().getId(),
                a.getDoctor().getName(),
                a.getDoctor().getSpecialization(),
                a.getAppointmentDate(),
                a.getAppointmentTime(),
                a.getStatus(),
                a.getReason()
        );
    }

    // ----------------------------------------------------------------
    // Getters and Setters
    // ----------------------------------------------------------------

    public Long getAppointmentId()               { return appointmentId; }
    public void setAppointmentId(Long v)          { this.appointmentId = v; }

    public Long getPatientId()                   { return patientId; }
    public void setPatientId(Long v)              { this.patientId = v; }

    public String getPatientName()               { return patientName; }
    public void setPatientName(String v)          { this.patientName = v; }

    public Long getDoctorId()                    { return doctorId; }
    public void setDoctorId(Long v)               { this.doctorId = v; }

    public String getDoctorName()                { return doctorName; }
    public void setDoctorName(String v)           { this.doctorName = v; }

    public String getDoctorSpecialization()      { return doctorSpecialization; }
    public void setDoctorSpecialization(String v) { this.doctorSpecialization = v; }

    public LocalDate getAppointmentDate()        { return appointmentDate; }
    public void setAppointmentDate(LocalDate v)   { this.appointmentDate = v; }

    public LocalTime getAppointmentTime()        { return appointmentTime; }
    public void setAppointmentTime(LocalTime v)   { this.appointmentTime = v; }

    public String getStatus()                    { return status; }
    public void setStatus(String v)               { this.status = v; }

    public String getReason()                    { return reason; }
    public void setReason(String v)               { this.reason = v; }
}
