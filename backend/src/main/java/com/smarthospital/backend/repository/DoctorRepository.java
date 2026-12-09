package com.smarthospital.backend.repository;

import com.smarthospital.backend.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for the Doctor entity.
 *
 * Inherits standard CRUD from JpaRepository<Doctor, Long>:
 *   save(), findById(), findAll(), deleteById(), count(), existsById(), etc.
 *
 * All methods below are derived-query methods — Spring Data generates
 * the JPQL automatically at startup; no @Query or SQL needed.
 */
@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    /**
     * Find all doctors in a given department.
     * Generated: SELECT d FROM Doctor d WHERE d.department.id = :departmentId
     */
    List<Doctor> findByDepartmentId(Long departmentId);

    /**
     * Find all available (or unavailable) doctors.
     * Generated: SELECT d FROM Doctor d WHERE d.available = :available
     */
    List<Doctor> findByAvailable(Boolean available);

    /**
     * Find all available doctors in a specific department.
     * Useful for showing bookable doctors on the appointment screen.
     */
    List<Doctor> findByDepartmentIdAndAvailable(Long departmentId, Boolean available);

    /**
     * Find doctors by specialization, case-insensitive partial match.
     * Useful for search/autocomplete.
     */
    List<Doctor> findBySpecializationContainingIgnoreCase(String specialization);

    /**
     * Check whether a doctor with the given email already exists.
     * Used for duplicate-email validation before saving.
     */
    boolean existsByEmail(String email);
    List<Doctor> findByDepartmentHospitalId(Long hospitalId);
}
