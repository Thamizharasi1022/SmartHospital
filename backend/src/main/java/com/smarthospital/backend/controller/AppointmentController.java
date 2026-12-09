package com.smarthospital.backend.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.smarthospital.backend.dto.AppointmentResponse;
import com.smarthospital.backend.dto.BookingRequest;
import com.smarthospital.backend.dto.BookingResult;
import com.smarthospital.backend.service.AppointmentService;
import com.smarthospital.backend.entity.Appointment;

import jakarta.validation.Valid;

/**
 * REST controller for appointment booking and retrieval.
 *
 * All error responses are produced by GlobalExceptionHandler;
 * this controller contains zero try/catch blocks.
 *
 * Endpoints:
 *   POST  /api/appointments                              → book appointment + issue token
 *   GET   /api/appointments/patient/{patientId}          → all appointments for a patient
 *   GET   /api/appointments/doctor/{doctorId}/date/{date}→ doctor's appointments on a date
 */
@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    // ----------------------------------------------------------------
    // POST /api/appointments  → 201 Created
    // ----------------------------------------------------------------

    /**
     * Books an appointment and generates a queue token atomically.
     *
     * Request body (JSON):
     * {
     *   "patientId":       1,
     *   "doctorId":        1,
     *   "appointmentDate": "2026-09-26",
     *   "appointmentTime": "10:00",
     *   "reason":          "General consultation"
     * }
     *
     * Success response (201):
     *   BookingResult — appointment details + assigned token number
     *
     * Error responses (via GlobalExceptionHandler):
     *   400 — past date, doctor unavailable, @Valid field violations
     *   404 — patient or doctor not found
     *   409 — duplicate active appointment
     */
    @PostMapping
    public ResponseEntity<BookingResult> bookAppointment(
            @RequestBody @Valid BookingRequest request) {

        BookingResult result = appointmentService.bookAppointment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    // ----------------------------------------------------------------
    // GET /api/appointments/patient/{patientId}  → 200 OK
    // ----------------------------------------------------------------

    /**
     * Returns every appointment on record for the given patient,
     * regardless of status (BOOKED, COMPLETED, CANCELLED).
     *
     * Each item is mapped to AppointmentResponse — no entity objects
     * are returned over the wire.
     */
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<AppointmentResponse>> getByPatient(
            @PathVariable Long patientId) {

        List<AppointmentResponse> body = appointmentService
                .getAppointmentsByPatient(patientId)
                .stream()
                .map(AppointmentResponse::from)
                .collect(Collectors.toList());

        return ResponseEntity.ok(body);
    }

    // ----------------------------------------------------------------
    // GET /api/appointments/doctor/{doctorId}/date/{date}  → 200 OK
    // ----------------------------------------------------------------

    /**
     * Returns all appointments for a doctor on a specific calendar date.
     * Used by the queue system to load a doctor's day schedule.
     *
     * Date path variable format: yyyy-MM-dd  (e.g. 2026-09-26)
     */
    @GetMapping("/doctor/{doctorId}/date/{date}")
    public ResponseEntity<List<AppointmentResponse>> getByDoctorAndDate(
            @PathVariable Long doctorId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        List<AppointmentResponse> body = appointmentService
                .getAppointmentsByDoctorAndDate(doctorId, date)
                .stream()
                .map(AppointmentResponse::from)
                .collect(Collectors.toList());

        return ResponseEntity.ok(body);
    }
    @PutMapping("/{appointmentId}/cancel")
    public ResponseEntity<AppointmentResponse> cancelAppointment(
            @PathVariable Long appointmentId) {

        Appointment appointment =
             appointmentService.cancelAppointment(appointmentId);

        return ResponseEntity.ok(AppointmentResponse.from(appointment));
    }
}
