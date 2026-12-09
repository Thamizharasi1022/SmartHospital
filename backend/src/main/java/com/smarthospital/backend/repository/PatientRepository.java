package com.smarthospital.backend.repository;

import com.smarthospital.backend.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for the Patient entity.
 *
 * Inherits standard CRUD from JpaRepository<Patient, Long>:
 *   save(), findById(), findAll(), deleteById(), count(), existsById(), etc.
 *
 * All methods below are derived-query methods — Spring Data JPA generates
 * their JPQL at startup; no @Query or SQL needed.
 */
@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    /**
     * Find a patient by their email address.
     * Generated: SELECT p FROM Patient p WHERE p.email = :email
     *
     * Used during login lookup and duplicate-email validation.
     * Returns Optional to force null-safe handling at the call site.
     */
    Optional<Patient> findByEmail(String email);

    /**
     * Find a patient by their phone number.
     * Generated: SELECT p FROM Patient p WHERE p.phone = :phone
     *
     * Used for duplicate-phone validation and phone-based lookup.
     */
    Optional<Patient> findByPhone(String phone);

    /**
     * Check whether a patient with the given email already exists.
     * Cheaper than findByEmail() when only existence matters —
     * issues a COUNT query rather than loading the full entity.
     */
    boolean existsByEmail(String email);

    /**
     * Check whether a patient with the given phone number already exists.
     * Used for unique-phone validation before saving a new patient.
     */
    boolean existsByPhone(String phone);
}
