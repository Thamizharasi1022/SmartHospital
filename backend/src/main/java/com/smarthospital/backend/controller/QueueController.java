package com.smarthospital.backend.controller;

import com.smarthospital.backend.dto.QueueTokenResponse;
import com.smarthospital.backend.entity.QueueToken;
import com.smarthospital.backend.service.QueueTokenService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * REST controller for reading queue state.
 *
 * All error responses are handled by GlobalExceptionHandler.
 *
 * Endpoints:
 *   GET /api/queue/doctor/{doctorId}/date/{date} → full ordered queue for a doctor session
 *   GET /api/queue/doctor/{doctorId}/current     → currently active token (today)
 */
@RestController
@RequestMapping("/api/queue")
public class QueueController {

    private final QueueTokenService queueTokenService;

    public QueueController(QueueTokenService queueTokenService) {
        this.queueTokenService = queueTokenService;
    }

    // ----------------------------------------------------------------
    // GET /api/queue/doctor/{doctorId}/date/{date}  → 200 OK
    // ----------------------------------------------------------------

    /**
     * Returns the complete, ordered queue for a doctor on a given date.
     *
     * Tokens are returned in ascending tokenNumber order (1, 2, 3 …).
     * Each item includes: tokenNumber, patientName, appointmentTime, status.
     *
     * Date path variable format: yyyy-MM-dd  (e.g. 2026-09-26)
     *
     * Returns an empty list [] if no tokens exist yet — never 404.
     */
    @GetMapping("/doctor/{doctorId}/date/{date}")
    public ResponseEntity<List<QueueTokenResponse>> getQueueByDoctorAndDate(
            @PathVariable Long doctorId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        List<QueueTokenResponse> body = queueTokenService
                .getQueueForDoctor(doctorId, date)
                .stream()
                .map(QueueTokenResponse::from)
                .collect(Collectors.toList());

        return ResponseEntity.ok(body);
    }

    // ----------------------------------------------------------------
    // GET /api/queue/doctor/{doctorId}/current  → 200 OK | 204 No Content
    // ----------------------------------------------------------------

    /**
     * Returns the token that is currently CALLED or IN_PROGRESS for the doctor
     * today (i.e. the token the doctor is actively dealing with right now).
     *
     * Implementation: looks for the lowest-numbered token whose status is
     * CALLED or IN_PROGRESS on today's date. If none exists (session hasn't
     * started yet, or all tokens are WAITING / COMPLETED / CANCELLED),
     * returns 204 No Content so the UI can display "No token being served".
     *
     * 204 is preferable to 404 here because "nothing is being served right now"
     * is a valid, expected state — not an error.
     */
    @GetMapping("/doctor/{doctorId}/current")
    public ResponseEntity<QueueTokenResponse> getCurrentToken(
            @PathVariable Long doctorId) {

        LocalDate today = LocalDate.now();

        // Among today's active tokens (CALLED or IN_PROGRESS),
        // pick the one with the lowest token number.
        Optional<QueueToken> current = queueTokenService
                .getQueueForDoctor(doctorId, today)
                .stream()
                .filter(t -> "CALLED".equals(t.getStatus())
                          || "IN_PROGRESS".equals(t.getStatus()))
                .findFirst();  // list is already ordered by tokenNumber ASC

        return current
                .map(t -> ResponseEntity.ok(QueueTokenResponse.from(t)))
                .orElse(ResponseEntity.noContent().build());
    }
}
