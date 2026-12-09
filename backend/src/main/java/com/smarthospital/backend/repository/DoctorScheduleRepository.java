package com.smarthospital.backend.repository;

import com.smarthospital.backend.entity.DoctorSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for the DoctorSchedule entity.
 *
 * Inherits standard CRUD from JpaRepository<DoctorSchedule, Long>.
 *
 * Derived-query methods below are auto-implemented by Spring Data JPA.
 */
@Repository
public interface DoctorScheduleRepository extends JpaRepository<DoctorSchedule, Long> {

    /**
     * Find all schedule slots for a specific doctor.
     * Generated: SELECT s FROM DoctorSchedule s WHERE s.doctor.id = :doctorId
     *
     * Primary query for building a doctor's weekly timetable.
     */
    List<DoctorSchedule> findByDoctorId(Long doctorId);

    /**
     * Find all schedule slots for a specific doctor on a specific day.
     * Generated: SELECT s FROM DoctorSchedule s
     *            WHERE s.doctor.id = :doctorId AND s.dayOfWeek = :dayOfWeek
     *
     * Used when checking a doctor's availability on a given day
     * (e.g. "Show me Monday slots for Dr. Smith").
     */
    List<DoctorSchedule> findByDoctorIdAndDayOfWeek(Long doctorId, String dayOfWeek);

    /**
     * Find all schedule slots across all doctors for a given day.
     * Useful for an admin overview of who is working on a specific day.
     */
    List<DoctorSchedule> findByDayOfWeek(String dayOfWeek);

    /**
     * Check whether a schedule slot already exists for the given doctor
     * on the given day — prevents accidental duplicate entries.
     */
    boolean existsByDoctorIdAndDayOfWeek(Long doctorId, String dayOfWeek);
}
