package com.smarthospital.backend.repository;

import com.smarthospital.backend.entity.Hospital;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for the Hospital entity.
 *
 * JpaRepository<Hospital, Long> provides out-of-the-box:
 *   save(), findById(), findAll(), deleteById(), count(), existsById(), etc.
 *
 * Custom query methods below are auto-implemented by Spring Data JPA
 * at runtime — no SQL or JPQL needed.
 */
@Repository
public interface HospitalRepository extends JpaRepository<Hospital, Long> {

    /**
     * Find a hospital by its exact name (case-sensitive).
     * Generated query: SELECT h FROM Hospital h WHERE h.name = :name
     */
    Optional<Hospital> findByName(String name);

    /**
     * Find all hospitals whose name contains the given substring,
     * ignoring case — useful for search/autocomplete features.
     * Generated query: SELECT h FROM Hospital h WHERE LOWER(h.name) LIKE LOWER('%:name%')
     */
    List<Hospital> findByNameContainingIgnoreCase(String name);

    /**
     * Check whether a hospital with the given name already exists.
     * Useful for duplicate validation before saving.
     */
    boolean existsByName(String name);
}
