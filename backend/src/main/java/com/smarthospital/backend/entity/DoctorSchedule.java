package com.smarthospital.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

/**
 * Represents a recurring weekly schedule slot for a doctor.
 *
 * Example: Dr. Smith works in Cardiology every Monday from 09:00 to 13:00
 * and accepts a maximum of 20 tokens per slot.
 *
 * Maps to the "doctor_schedule" table.
 * Each DoctorSchedule belongs to one Doctor (@ManyToOne — owning side, holds doctor_id FK).
 */
@Entity
@Table(name = "doctor_schedule")
public class DoctorSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Many-to-one relationship with Doctor.
     *
     * This side owns the foreign key column "doctor_id".
     * FetchType.LAZY : the Doctor is only loaded when explicitly accessed,
     *                  preventing unnecessary joins when listing schedules.
     * optional=false : a schedule must always be linked to a doctor.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    /**
     * Day of the week for this schedule slot.
     * Expected values: MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY
     * Stored as a String for readability in the DB.
     */
    @NotBlank(message = "Day of week is required")
    @Column(name = "day_of_week", nullable = false)
    private String dayOfWeek;

    /**
     * Time the doctor's session begins (e.g. 09:00).
     * Stored as TIME in MySQL via Hibernate's LocalTime mapping.
     */
    @NotNull(message = "Start time is required")
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    /**
     * Time the doctor's session ends (e.g. 13:00).
     * Stored as TIME in MySQL.
     */
    @NotNull(message = "End time is required")
    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    /**
     * Maximum number of appointment tokens allowed in this schedule slot.
     * Must be at least 1.
     */
    @NotNull(message = "Token limit is required")
    @Min(value = 1, message = "Token limit must be at least 1")
    @Column(name = "token_limit", nullable = false)
    private Integer tokenLimit;

    // ----------------------------------------------------------------
    // Constructors
    // ----------------------------------------------------------------

    public DoctorSchedule() {
    }

    public DoctorSchedule(Doctor doctor, String dayOfWeek,
                          LocalTime startTime, LocalTime endTime,
                          Integer tokenLimit) {
        this.doctor = doctor;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.tokenLimit = tokenLimit;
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

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public Integer getTokenLimit() {
        return tokenLimit;
    }

    public void setTokenLimit(Integer tokenLimit) {
        this.tokenLimit = tokenLimit;
    }

    // ----------------------------------------------------------------
    // toString — references doctor.id only to avoid lazy-load in logs
    // ----------------------------------------------------------------

    @Override
    public String toString() {
        return "DoctorSchedule{" +
                "id=" + id +
                ", doctorId=" + (doctor != null ? doctor.getId() : null) +
                ", dayOfWeek='" + dayOfWeek + '\'' +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", tokenLimit=" + tokenLimit +
                '}';
    }
}
