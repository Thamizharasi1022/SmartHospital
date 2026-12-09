package com.smarthospital.backend.repository;

import com.smarthospital.backend.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Spring Data JPA repository for the Appointment entity.
 *
 * Inherits standard CRUD from JpaRepository<Appointment, Long>:
 *   save(), findById(), findAll(), deleteById(), count(), existsById(), etc.
 *
 * All methods below are derived-query methods — Spring Data generates
 * their JPQL at startup; no @Query or SQL needed.
 */
@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    /**
     * Find all appointments booked by a specific patient.
     * Generated: SELECT a FROM Appointment a WHERE a.patient.id = :patientId
     *
     * Used to show a patient's full appointment history.
     */
    List<Appointment> findByPatientId(Long patientId);

    /**
     * Find all appointments assigned to a specific doctor.
     * Generated: SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId
     *
     * Used to show a doctor's full appointment list.
     */
    List<Appointment> findByDoctorId(Long doctorId);

    /**
     * Find all appointments for a specific doctor on a specific date.
     * Generated: SELECT a FROM Appointment a
     *            WHERE a.doctor.id = :doctorId
     *            AND   a.appointmentDate = :appointmentDate
     *
     * Core query for the queue system — determines how many slots
     * are already booked for a doctor on a given day.
     */
    List<Appointment> findByDoctorIdAndAppointmentDate(Long doctorId, LocalDate appointmentDate);

    /**
     * Find all appointments for a specific patient on a specific date.
     * Generated: SELECT a FROM Appointment a
     *            WHERE a.patient.id = :patientId
     *            AND   a.appointmentDate = :appointmentDate
     *
     * Used to check for duplicate bookings on the same day.
     */
    List<Appointment> findByPatientIdAndAppointmentDate(Long patientId, LocalDate appointmentDate);

    /**
     * Find all appointments for a specific doctor filtered by status.
     * Example: find all BOOKED appointments for a doctor (active queue).
     */
    List<Appointment> findByDoctorIdAndStatus(Long doctorId, String status);

    /**
     * Find all appointments for a specific patient filtered by status.
     * Example: find all upcoming (BOOKED) appointments for a patient.
     */
    List<Appointment> findByPatientIdAndStatus(Long patientId, String status);

    /**
     * Count how many appointments a doctor has on a given date with a given status.
     * Generated: SELECT COUNT(a) FROM Appointment a
     *            WHERE a.doctor.id = :doctorId
     *            AND   a.appointmentDate = :appointmentDate
     *            AND   a.status = :status
     *
     * Used to check whether the doctor's token limit for the day has been reached
     * before allowing a new booking (avoids loading the full list just to count).
     */
    long countByDoctorIdAndAppointmentDateAndStatus(Long doctorId, LocalDate appointmentDate, String status);
}
