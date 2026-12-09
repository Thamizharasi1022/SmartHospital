
package com.smarthospital.backend.dto;

public class DoctorResponse {

    private Long id;
    private String name;
    private String specialization;
    private String phone;
    private String email;
    private Boolean available;

    private Long departmentId;
    private String departmentName;

    // Hospital details
    private Long hospitalId;
    private String hospitalName;
    private String hospitalAddress;
    private String hospitalPhone;

    public DoctorResponse() {
    }

    public DoctorResponse(
            Long id,
            String name,
            String specialization,
            String phone,
            String email,
            Boolean available,
            Long departmentId,
            String departmentName,
            Long hospitalId,
            String hospitalName,
            String hospitalAddress,
            String hospitalPhone) {

        this.id = id;
        this.name = name;
        this.specialization = specialization;
        this.phone = phone;
        this.email = email;
        this.available = available;
        this.departmentId = departmentId;
        this.departmentName = departmentName;

        this.hospitalId = hospitalId;
        this.hospitalName = hospitalName;
        this.hospitalAddress = hospitalAddress;
        this.hospitalPhone = hospitalPhone;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSpecialization() {
        return specialization;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public Boolean getAvailable() {
        return available;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public Long getHospitalId() {
        return hospitalId;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public String getHospitalAddress() {
        return hospitalAddress;
    }

    public String getHospitalPhone() {
        return hospitalPhone;
    }
}