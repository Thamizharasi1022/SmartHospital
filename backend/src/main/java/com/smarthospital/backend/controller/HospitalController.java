
package com.smarthospital.backend.controller;

import com.smarthospital.backend.dto.HospitalResponse;
import com.smarthospital.backend.entity.Doctor;
import com.smarthospital.backend.entity.Hospital;
import com.smarthospital.backend.repository.DoctorRepository;
import com.smarthospital.backend.repository.HospitalRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hospitals")
@CrossOrigin
public class HospitalController {

    private final HospitalRepository hospitalRepository;
    private final DoctorRepository doctorRepository;

    public HospitalController(
            HospitalRepository hospitalRepository,
            DoctorRepository doctorRepository) {

        this.hospitalRepository = hospitalRepository;
        this.doctorRepository = doctorRepository;
    }

    @GetMapping
    public ResponseEntity<List<HospitalResponse>> getAllHospitals() {

        List<HospitalResponse> hospitals = hospitalRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();

        return ResponseEntity.ok(hospitals);
    }

    @GetMapping("/{id}")
    public ResponseEntity<HospitalResponse> getHospitalById(
            @PathVariable Long id) {

        return hospitalRepository.findById(id)
                .map(this::convertToResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Future feature:
    // Get all doctors belonging to a specific hospital
    @GetMapping("/{id}/doctors")
    public ResponseEntity<List<Doctor>> getDoctorsByHospital(
            @PathVariable Long id) {

        if (!hospitalRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        List<Doctor> doctors =
                doctorRepository.findByDepartmentHospitalId(id);

        return ResponseEntity.ok(doctors);
    }

    private HospitalResponse convertToResponse(Hospital hospital) {

        return new HospitalResponse(
                hospital.getId(),
                hospital.getName(),
                hospital.getAddress(),
                hospital.getPhone()
        );
    }
}
