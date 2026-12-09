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
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Tracks which token number a doctor is currently serving on a given date.
 *
 * Maps to the "queue_status" table.
 *
 * There is exactly ONE QueueStatus row per (doctor, queueDate) pair —
 * enforced by a DB-level unique constraint. The service layer creates this
 * record when the first token is issued for the day, then advances
 * currentTokenNumber as the doctor calls each patient.
 *
 * Design rationale:
 *   Keeping a separate "current position" record avoids scanning all
 *   QueueToken rows to find the highest CALLED/IN_PROGRESS token on
 *   every queue-advance event. It acts as a lightweight pointer into
 *   the token sequence.
 */
@Entity
@Table(
        name = "queue_status",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_queue_status_doctor_date",
                        columnNames = {"doctor_id", "queue_date"}
                )
        }
)
public class QueueStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The doctor whose queue state this record represents.
     * LAZY fetch: the Doctor object is rarely needed when polling queue position.
     * optional=false: a QueueStatus must always belong to a doctor.
     */
    @NotNull(message = "Doctor is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    /**
     * The date this queue status applies to.
     * Combined with doctor_id it uniquely identifies the queue for a session.
     */
    @NotNull(message = "Queue date is required")
    @Column(name = "queue_date", nullable = false)
    private LocalDate queueDate;

    /**
     * The token number the doctor is currently serving (or most recently called).
     * Null until the first token is called; then incremented by the service layer.
     *
     * Nullable by design — 0 would be ambiguous (token numbers start at 1),
     * so null clearly means "no token has been called yet today".
     */
    @Column(name = "current_token_number")
    private Integer currentTokenNumber;

    /**
     * Timestamp of the last time currentTokenNumber was changed.
     * Updated automatically by @PreUpdate and set on @PrePersist.
     * Useful for displaying "last updated X minutes ago" in the UI.
     */
    @Column(name = "last_updated_at", nullable = false)
    private LocalDateTime lastUpdatedAt;

    // ----------------------------------------------------------------
    // Lifecycle callbacks
    // ----------------------------------------------------------------

    @PrePersist
    protected void onCreate() {
        this.lastUpdatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.lastUpdatedAt = LocalDateTime.now();
    }

    // ----------------------------------------------------------------
    // Constructors
    // ----------------------------------------------------------------

    public QueueStatus() {
    }

    public QueueStatus(Doctor doctor, LocalDate queueDate, Integer currentTokenNumber) {
        this.doctor = doctor;
        this.queueDate = queueDate;
        this.currentTokenNumber = currentTokenNumber;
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

    public Integer getCurrentTokenNumber() {
        return currentTokenNumber;
    }

    public void setCurrentTokenNumber(Integer currentTokenNumber) {
        this.currentTokenNumber = currentTokenNumber;
    }

    public LocalDateTime getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    public void setLastUpdatedAt(LocalDateTime lastUpdatedAt) {
        this.lastUpdatedAt = lastUpdatedAt;
    }

    // ----------------------------------------------------------------
    // toString — uses doctorId only to avoid lazy-load in logs
    // ----------------------------------------------------------------

    @Override
    public String toString() {
        return "QueueStatus{" +
                "id=" + id +
                ", doctorId=" + (doctor != null ? doctor.getId() : null) +
                ", queueDate=" + queueDate +
                ", currentTokenNumber=" + currentTokenNumber +
                ", lastUpdatedAt=" + lastUpdatedAt +
                '}';
    }
}
