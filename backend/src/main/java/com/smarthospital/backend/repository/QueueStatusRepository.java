package com.smarthospital.backend.repository;

import com.smarthospital.backend.entity.QueueStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for the QueueStatus entity.
 *
 * Inherits standard CRUD from JpaRepository<QueueStatus, Long>.
 * All methods are derived-query methods — Spring Data generates JPQL at startup.
 */
@Repository
public interface QueueStatusRepository extends JpaRepository<QueueStatus, Long> {

    /**
     * Find the queue status for a specific doctor on a specific date.
     * Generated: SELECT s FROM QueueStatus s
     *            WHERE s.doctor.id = :doctorId AND s.queueDate = :queueDate
     *
     * This is the primary read operation for the queue display:
     * returns the current token being served so the waiting room
     * screen can show "Now serving: #5".
     *
     * Returns Optional.empty() if no session has started yet for that day.
     */
    Optional<QueueStatus> findByDoctorIdAndQueueDate(Long doctorId, LocalDate queueDate);

    /**
     * Find all queue statuses for a doctor across all dates.
     * Useful for a doctor's session history view.
     */
    List<QueueStatus> findByDoctorId(Long doctorId);

    /**
     * Check whether a queue session already exists for a doctor on a date.
     * Called before creating a new QueueStatus to prevent duplicates
     * (the DB unique constraint is the hard guard; this is the soft guard
     * that lets the service give a meaningful error instead of a DB exception).
     */
    boolean existsByDoctorIdAndQueueDate(Long doctorId, LocalDate queueDate);
}
