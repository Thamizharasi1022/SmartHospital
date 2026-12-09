package com.smarthospital.backend.repository;

import com.smarthospital.backend.entity.QueueToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for the QueueToken entity.
 *
 * Inherits standard CRUD from JpaRepository<QueueToken, Long>.
 * All methods are derived-query methods — Spring Data generates JPQL at startup.
 */
@Repository
public interface QueueTokenRepository extends JpaRepository<QueueToken, Long> {

    /**
     * Find all tokens for a doctor on a specific date, ordered by token number.
     * Generated: SELECT t FROM QueueToken t
     *            WHERE t.doctor.id = :doctorId AND t.queueDate = :queueDate
     *            ORDER BY t.tokenNumber ASC
     *
     * Used to display the full queue list for a doctor session.
     */
    List<QueueToken> findByDoctorIdAndQueueDateOrderByTokenNumberAsc(
            Long doctorId, LocalDate queueDate);

    /**
     * Find a specific token by doctor, date and token number.
     * Generated: SELECT t FROM QueueToken t
     *            WHERE t.doctor.id = :doctorId
     *            AND   t.queueDate = :queueDate
     *            AND   t.tokenNumber = :tokenNumber
     *
     * Used when advancing the queue to a specific position.
     */
    Optional<QueueToken> findByDoctorIdAndQueueDateAndTokenNumber(
            Long doctorId, LocalDate queueDate, Integer tokenNumber);

    /**
     * Find the active (non-CANCELLED, non-COMPLETED) token for a patient
     * through their appointment, on a given doctor and date.
     *
     * Generated: SELECT t FROM QueueToken t
     *            WHERE t.appointment.patient.id = :patientId
     *            AND   t.doctor.id = :doctorId
     *            AND   t.queueDate = :queueDate
     *            AND   t.status NOT IN ('CANCELLED', 'COMPLETED')
     *
     * Core duplicate-token guard: called before issuing a new token to
     * ensure the patient doesn't already have an active slot.
     */
    Optional<QueueToken> findByAppointmentPatientIdAndDoctorIdAndQueueDateAndStatusNotIn(
            Long patientId, Long doctorId, LocalDate queueDate, List<String> excludedStatuses);

    /**
     * Find the token linked to a specific appointment.
     * Generated: SELECT t FROM QueueToken t WHERE t.appointment.id = :appointmentId
     *
     * Used to look up a patient's token from their appointment record.
     */
    Optional<QueueToken> findByAppointmentId(Long appointmentId);

    /**
     * Find all tokens for a doctor and date matching a specific status.
     * Example: find all WAITING tokens to show remaining queue depth.
     */
    List<QueueToken> findByDoctorIdAndQueueDateAndStatus(
            Long doctorId, LocalDate queueDate, String status);

    /**
     * Count tokens for a doctor on a date with a given status.
     * Cheaper than loading the full list when only the count matters
     * (e.g. "X patients still waiting").
     */
    long countByDoctorIdAndQueueDateAndStatus(
            Long doctorId, LocalDate queueDate, String status);

    /**
     * Find the highest token number issued so far for a doctor on a date.
     * Used by the service layer to compute the NEXT token number:
     *   nextToken = max + 1 (or 1 if no tokens exist yet).
     *
     * Returns Optional.empty() when no tokens exist yet for that day.
     */
    Optional<QueueToken> findTopByDoctorIdAndQueueDateOrderByTokenNumberDesc(
            Long doctorId, LocalDate queueDate);
}
