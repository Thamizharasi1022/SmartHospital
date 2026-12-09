package com.smarthospital.backend.repository;

import com.smarthospital.backend.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for the Department entity.
 *
 * JpaRepository<Department, Long> provides all standard CRUD operations.
 *
 * Custom query methods below are derived from method names — Spring Data JPA
 * parses them and generates the JPQL automatically.
 */
@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    /**
     * Find all departments that belong to a specific hospital.
     * Generated query: SELECT d FROM Department d WHERE d.hospital.id = :hospitalId
     *
     * This is the primary way to list departments for a given hospital
     * without loading the full Hospital object with its collection.
     */
    List<Department> findByHospitalId(Long hospitalId);

    /**
     * Find all departments whose name contains the given substring,
     * ignoring case.
     */
    List<Department> findByNameContainingIgnoreCase(String name);

    /**
     * Check whether a department with the given name exists under
     * a specific hospital — useful for preventing duplicate departments.
     */
    boolean existsByNameAndHospitalId(String name, Long hospitalId);
}
