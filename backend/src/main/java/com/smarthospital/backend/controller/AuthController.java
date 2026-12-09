
package com.smarthospital.backend.controller;

import com.smarthospital.backend.dto.LoginRequest;
import com.smarthospital.backend.entity.Patient;
import com.smarthospital.backend.repository.PatientRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    private final PatientRepository patientRepository;

    public AuthController(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        Patient patient = patientRepository
                .findByEmail(request.getEmail())
                .orElse(null);

        if (patient == null) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Invalid email or password");

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(response);
        }

        if (!patient.getPassword().equals(request.getPassword())) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Invalid email or password");

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(response);
        }

        Map<String, Object> response = new HashMap<>();

        response.put("id", patient.getId());
        response.put("name", patient.getName());
        response.put("email", patient.getEmail());
        response.put("phone", patient.getPhone());

        return ResponseEntity.ok(response);
    }
}
