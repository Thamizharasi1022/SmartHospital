package com.smarthospital.backend.controller;

import com.smarthospital.backend.entity.DoctorSchedule;
import com.smarthospital.backend.repository.DoctorScheduleRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/doctor-schedules")
@CrossOrigin
public class DoctorScheduleController {

    private final DoctorScheduleRepository doctorScheduleRepository;

    public DoctorScheduleController(
            DoctorScheduleRepository doctorScheduleRepository) {
        this.doctorScheduleRepository = doctorScheduleRepository;
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<Map<String, Object>>> getDoctorSchedule(
            @PathVariable Long doctorId) {

        List<DoctorSchedule> schedules =
                doctorScheduleRepository.findByDoctorId(doctorId);

        List<Map<String, Object>> response = schedules.stream()
                .map(this::convertToResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/doctor/{doctorId}/day/{dayOfWeek}")
    public ResponseEntity<List<Map<String, Object>>> getDoctorScheduleByDay(
            @PathVariable Long doctorId,
            @PathVariable String dayOfWeek) {

        List<DoctorSchedule> schedules =
                doctorScheduleRepository.findByDoctorIdAndDayOfWeek(
                        doctorId,
                        dayOfWeek.toUpperCase()
                );

        List<Map<String, Object>> response = schedules.stream()
                .map(this::convertToResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    private Map<String, Object> convertToResponse(
            DoctorSchedule schedule) {

        Map<String, Object> response = new HashMap<>();

        response.put("id", schedule.getId());
        response.put("dayOfWeek", schedule.getDayOfWeek());
        response.put("startTime", schedule.getStartTime());
        response.put("endTime", schedule.getEndTime());
        response.put("tokenLimit", schedule.getTokenLimit());

        return response;
    }
}