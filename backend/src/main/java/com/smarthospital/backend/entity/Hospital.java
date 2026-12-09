
package com.smarthospital.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a hospital in the Smart Hospital system.
 *
 * Maps to the "hospital" table in the database.
 * One Hospital can have many Departments.
 */
@Entity
@Table(name = "hospital")
public class Hospital {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Hospital name is required")
    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "address")
    private String address;

    @Column(name = "phone")
    private String phone;

    /**
     * One Hospital can have many Departments.
     *
     * JsonIgnore is used here to prevent:
     *
     * Hospital -> Department -> Hospital -> Department...
     *
     * from being serialized into JSON.
     *
     * It also prevents the lazy-loading error when the
     * Hospital API response is generated.
     */
    @JsonIgnore
    @OneToMany(
            mappedBy = "hospital",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<Department> departments = new ArrayList<>();

    // ------------------------------------------------------------
    // Constructors
    // ------------------------------------------------------------

    public Hospital() {
    }

    public Hospital(String name, String address, String phone) {
        this.name = name;
        this.address = address;
        this.phone = phone;
    }

    // ------------------------------------------------------------
    // Department relationship helpers
    // ------------------------------------------------------------

    public void addDepartment(Department department) {
        departments.add(department);
        department.setHospital(this);
    }

    public void removeDepartment(Department department) {
        departments.remove(department);
        department.setHospital(null);
    }

    // ------------------------------------------------------------
    // Getters and Setters
    // ------------------------------------------------------------

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public List<Department> getDepartments() {
        return departments;
    }

    public void setDepartments(List<Department> departments) {
        this.departments = departments;
    }

    // ------------------------------------------------------------
    // toString
    // ------------------------------------------------------------

    @Override
    public String toString() {
        return "Hospital{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", address='" + address + '\'' +
                ", phone='" + phone + '\'' +
                '}';
    }
}
