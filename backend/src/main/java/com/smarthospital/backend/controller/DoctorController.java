package com.smarthospital.backend.controller;

import com.smarthospital.backend.entity.Doctor;
import com.smarthospital.backend.repository.DoctorRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/doctors")
@CrossOrigin
public class DoctorController {

    private final DoctorRepository doctorRepository;

    public DoctorController(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllDoctors() {

        List<Doctor> doctors = doctorRepository.findAll();

        List<Map<String, Object>> response = doctors.stream()
                .map(this::convertToResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getDoctorById(
            @PathVariable Long id) {

        return doctorRepository.findById(id)
                .map(doctor -> ResponseEntity.ok(convertToResponse(doctor)))
                .orElse(ResponseEntity.notFound().build());
    }

    private Map<String, Object> convertToResponse(Doctor doctor) {

        Map<String, Object> response = new HashMap<>();

        response.put("id", doctor.getId());
        response.put("name", doctor.getName());
        response.put("email", doctor.getEmail());
        response.put("phone", doctor.getPhone());
        response.put("specialization", doctor.getSpecialization());
        response.put("available", doctor.getAvailable());

        // Department details
        if (doctor.getDepartment() != null) {

            response.put(
                    "departmentId",
                    doctor.getDepartment().getId()
            );

            response.put(
                    "departmentName",
                    doctor.getDepartment().getName()
            );

            // Hospital details
            if (doctor.getDepartment().getHospital() != null) {

                response.put(
                        "hospitalId",
                        doctor.getDepartment()
                                .getHospital()
                                .getId()
                );

                response.put(
                        "hospitalName",
                        doctor.getDepartment()
                                .getHospital()
                                .getName()
                );

                response.put(
                        "hospitalAddress",
                        doctor.getDepartment()
                                .getHospital()
                                .getAddress()
                );

                response.put(
                        "hospitalPhone",
                        doctor.getDepartment()
                                .getHospital()
                                .getPhone()
                );
            }
        }

        // Doctor working hours
        response.put(
                "morningStart",
                doctor.getMorningStart()
        );

        response.put(
                "morningEnd",
                doctor.getMorningEnd()
        );

        response.put(
                "eveningStart",
                doctor.getEveningStart()
        );

        response.put(
                "eveningEnd",
                doctor.getEveningEnd()
        );

        return response;
    }
}