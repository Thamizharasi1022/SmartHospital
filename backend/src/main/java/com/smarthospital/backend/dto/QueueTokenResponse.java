
package com.smarthospital.backend.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class QueueTokenResponse {

    private Long tokenId;
    private Integer tokenNumber;
    private String tokenStatus;
    private LocalDate queueDate;

    private Long appointmentId;
    private LocalTime appointmentTime;

    private Long patientId;
    private String patientName;

    private Long doctorId;
    private String doctorName;

    public QueueTokenResponse() {
    }

    public QueueTokenResponse(
            Long tokenId,
            Integer tokenNumber,
            String tokenStatus,
            LocalDate queueDate,
            Long appointmentId,
            LocalTime appointmentTime,
            Long patientId,
            String patientName,
            Long doctorId,
            String doctorName) {

        this.tokenId = tokenId;
        this.tokenNumber = tokenNumber;
        this.tokenStatus = tokenStatus;
        this.queueDate = queueDate;
        this.appointmentId = appointmentId;
        this.appointmentTime = appointmentTime;
        this.patientId = patientId;
        this.patientName = patientName;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
    }

    public static QueueTokenResponse from(
            com.smarthospital.backend.entity.QueueToken token) {

        return new QueueTokenResponse(
                token.getId(),
                token.getTokenNumber(),
                token.getStatus(),
                token.getQueueDate(),
                token.getAppointment().getId(),
                token.getAppointment().getAppointmentTime(),
                token.getAppointment().getPatient().getId(),
                token.getAppointment().getPatient().getName(),
                token.getDoctor().getId(),
                token.getDoctor().getName()
        );
    }

    public Long getTokenId() {
        return tokenId;
    }

    public void setTokenId(Long tokenId) {
        this.tokenId = tokenId;
    }

    public Integer getTokenNumber() {
        return tokenNumber;
    }

    public void setTokenNumber(Integer tokenNumber) {
        this.tokenNumber = tokenNumber;
    }

    public String getTokenStatus() {
        return tokenStatus;
    }

    public void setTokenStatus(String tokenStatus) {
        this.tokenStatus = tokenStatus;
    }

    public LocalDate getQueueDate() {
        return queueDate;
    }

    public void setQueueDate(LocalDate queueDate) {
        this.queueDate = queueDate;
    }

    public Long getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(Long appointmentId) {
        this.appointmentId = appointmentId;
    }

    public LocalTime getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(LocalTime appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }
}