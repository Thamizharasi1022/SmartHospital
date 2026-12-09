package com.smarthospital.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Represents a single appointment booking in the Smart Hospital system.
 *
 * Maps to the "appointment" table.
 *
 * Relationships (both owning sides live here — this table holds both FKs):
 *   patient_id FK  →  patient.id   (@ManyToOne)
 *   doctor_id  FK  →  doctor.id    (@ManyToOne)
 *
 * Status lifecycle:
 *   BOOKED → COMPLETED  (appointment was attended)
 *   BOOKED → CANCELLED  (patient or admin cancelled)
 */
@Entity
@Table(name = "appointment")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The patient who booked this appointment.
     *
     * Owning side — holds the patient_id FK column.
     * LAZY fetch: avoids loading the full Patient on every Appointment query.
     * optional=false: every appointment must have a patient.
     */
    @NotNull(message = "Patient is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    /**
     * The doctor for whom this appointment is booked.
     *
     * Owning side — holds the doctor_id FK column.
     * LAZY fetch: avoids loading the full Doctor on every Appointment query.
     * optional=false: every appointment must have a doctor.
     */
    @NotNull(message = "Doctor is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    /**
     * Calendar date of the appointment — stored as DATE in MySQL.
     */
    @NotNull(message = "Appointment date is required")
    @Column(name = "appointment_date", nullable = false)
    private LocalDate appointmentDate;

    /**
     * Scheduled time slot of the appointment — stored as TIME in MySQL.
     */
    @NotNull(message = "Appointment time is required")
    @Column(name = "appointment_time", nullable = false)
    private LocalTime appointmentTime;

    /**
     * Current status of the appointment.
     * Valid values: BOOKED, COMPLETED, CANCELLED
     *
     * Stored as a plain String for simplicity. Will be validated
     * in the service layer. Can be migrated to an @Enumerated field later
     * without a schema change (column type stays VARCHAR).
     */
    @NotBlank(message = "Status is required")
    @Column(name = "status", nullable = false)
    private String status;

    /**
     * Optional reason or notes provided by the patient at booking time
     * (e.g. "Follow-up visit", "Chest pain").
     */
    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    /**
     * Timestamp of when this appointment record was first created.
     * Set automatically by @PrePersist — never set by callers.
     * updatable=false ensures Hibernate never overwrites it on UPDATE.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // ----------------------------------------------------------------
    // Lifecycle callback
    // ----------------------------------------------------------------

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        // Default status to BOOKED if not explicitly set before saving
        if (this.status == null || this.status.isBlank()) {
            this.status = "BOOKED";
        }
    }

    // ----------------------------------------------------------------
    // Constructors
    // ----------------------------------------------------------------

    public Appointment() {
    }

    public Appointment(Patient patient, Doctor doctor,
                       LocalDate appointmentDate, LocalTime appointmentTime,
                       String status, String reason) {
        this.patient = patient;
        this.doctor = doctor;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.status = status;
        this.reason = reason;
    }

    // ----------------------------------------------------------------
    // Getters and Setters
    // ----------------------------------------------------------------

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public void setDoctor(Doctor doctor) {
        this.doctor = doctor;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(LocalDate appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public LocalTime getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(LocalTime appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // ----------------------------------------------------------------
    // toString — references FK ids only to avoid triggering lazy loads
    // ----------------------------------------------------------------

    @Override
    public String toString() {
        return "Appointment{" +
                "id=" + id +
                ", patientId=" + (patient != null ? patient.getId() : null) +
                ", doctorId=" + (doctor != null ? doctor.getId() : null) +
                ", appointmentDate=" + appointmentDate +
                ", appointmentTime=" + appointmentTime +
                ", status='" + status + '\'' +
                ", reason='" + reason + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
