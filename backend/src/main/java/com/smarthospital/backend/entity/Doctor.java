package com.smarthospital.backend.entity;

import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String email;

    private String phone;

    private String specialization;

    private Boolean available;

    // Doctor working hours
    private LocalTime morningStart;
    private LocalTime morningEnd;

    private LocalTime eveningStart;
    private LocalTime eveningEnd;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "department_id")
    @JsonIgnore
    private Department department;

    public Doctor() {
}

public Doctor(String name, String email, String phone,
              String specialization, boolean available,
              Department department) {
    this.name = name;
    this.email = email;
    this.phone = phone;
    this.specialization = specialization;
    this.available = available;
    this.department = department;
}

    // ID
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    // Name
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // Email
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Phone
    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    // Specialization
    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    // Available
    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }

    // Morning working time
    public LocalTime getMorningStart() {
        return morningStart;
    }

    public void setMorningStart(LocalTime morningStart) {
        this.morningStart = morningStart;
    }

    public LocalTime getMorningEnd() {
        return morningEnd;
    }

    public void setMorningEnd(LocalTime morningEnd) {
        this.morningEnd = morningEnd;
    }

    // Evening working time
    public LocalTime getEveningStart() {
        return eveningStart;
    }

    public void setEveningStart(LocalTime eveningStart) {
        this.eveningStart = eveningStart;
    }

    public LocalTime getEveningEnd() {
        return eveningEnd;
    }

    public void setEveningEnd(LocalTime eveningEnd) {
        this.eveningEnd = eveningEnd;
    }

    // Department
    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }
}