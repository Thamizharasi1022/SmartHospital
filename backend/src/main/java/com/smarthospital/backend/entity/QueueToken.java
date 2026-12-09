package com.smarthospital.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a patient's position in the queue for a doctor on a specific date.
 *
 * Maps to the "queue_token" table.
 *
 * Business rules enforced here:
 *   1. The combination (doctor_id, queue_date, token_number) is UNIQUE —
 *      enforced by a DB-level unique constraint (see @Table uniqueConstraints).
 *      This prevents duplicate token numbers for the same doctor on the same day.
 *   2. Each token maps to exactly one Appointment via @OneToOne.
 *      This prevents a patient from holding multiple active tokens for the
 *      same doctor/date (enforced by appointment_id being unique in this table).
 *   3. Token NUMBER GENERATION is intentionally left to the service layer —
 *      this entity stores the number but does not compute it.
 *
 * Status lifecycle:
 *   WAITING → CALLED → IN_PROGRESS → COMPLETED
 *   WAITING / CALLED / IN_PROGRESS → CANCELLED
 */
@Entity
@Table(
        name = "queue_token",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_queue_token_doctor_date_number",
                        columnNames = {"doctor_id", "queue_date", "token_number"}
                )
        }
)
public class QueueToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The appointment this token was issued for.
     *
     * @OneToOne — one token per appointment, no sharing.
     * The FK column appointment_id is unique by default via @OneToOne,
     * preventing a patient from receiving two tokens for the same appointment.
     * LAZY fetch: we rarely need the full Appointment when managing the queue.
     */
    @NotNull(message = "Appointment is required")
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "appointment_id", nullable = false, unique = true)
    private Appointment appointment;

    /**
     * Denormalised reference to the doctor — duplicates appointment.doctor,
     * but avoids a join through the appointment table on every queue query.
     * Must always match appointment.doctor; enforced by the service layer.
     *
     * LAZY fetch: the Doctor is rarely needed when simply advancing the queue.
     * optional=false: a token always belongs to a doctor.
     */
    @NotNull(message = "Doctor is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    /**
     * The date this token is valid for.
     * Stored as DATE in MySQL.
     */
    @NotNull(message = "Queue date is required")
    @Column(name = "queue_date", nullable = false)
    private LocalDate queueDate;

    /**
     * Sequential position in the doctor's queue for the given date.
     * Starts at 1. Must be ≥ 1 (validated by @Min).
     * Uniqueness across (doctor_id, queue_date) is enforced by the DB constraint above.
     *
     * Token numbers are assigned by the service layer, not generated here.
     */
    @NotNull(message = "Token number is required")
    @Min(value = 1, message = "Token number must be at least 1")
    @Column(name = "token_number", nullable = false)
    private Integer tokenNumber;

    /**
     * Current lifecycle status of this token.
     * Valid values: WAITING, CALLED, IN_PROGRESS, COMPLETED, CANCELLED
     * Defaults to WAITING on first persist (see @PrePersist).
     */
    @NotBlank(message = "Status is required")
    @Column(name = "status", nullable = false)
    private String status;

    /**
     * Timestamp of when this token was issued.
     * Set automatically by @PrePersist; never updated.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // ----------------------------------------------------------------
    // Lifecycle callback
    // ----------------------------------------------------------------

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.status == null || this.status.isBlank()) {
            this.status = "WAITING";
        }
    }

    // ----------------------------------------------------------------
    // Constructors
    // ----------------------------------------------------------------

    public QueueToken() {
    }

    public QueueToken(Appointment appointment, Doctor doctor,
                      LocalDate queueDate, Integer tokenNumber, String status) {
        this.appointment = appointment;
        this.doctor = doctor;
        this.queueDate = queueDate;
        this.tokenNumber = tokenNumber;
        this.status = status;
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

    public Appointment getAppointment() {
        return appointment;
    }

    public void setAppointment(Appointment appointment) {
        this.appointment = appointment;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public void setDoctor(Doctor doctor) {
        this.doctor = doctor;
    }

    public LocalDate getQueueDate() {
        return queueDate;
    }

    public void setQueueDate(LocalDate queueDate) {
        this.queueDate = queueDate;
    }

    public Integer getTokenNumber() {
        return tokenNumber;
    }

    public void setTokenNumber(Integer tokenNumber) {
        this.tokenNumber = tokenNumber;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // ----------------------------------------------------------------
    // toString — uses IDs only to avoid triggering lazy loads in logs
    // ----------------------------------------------------------------

    @Override
    public String toString() {
        return "QueueToken{" +
                "id=" + id +
                ", appointmentId=" + (appointment != null ? appointment.getId() : null) +
                ", doctorId=" + (doctor != null ? doctor.getId() : null) +
                ", queueDate=" + queueDate +
                ", tokenNumber=" + tokenNumber +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
