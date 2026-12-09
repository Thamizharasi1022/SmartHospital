package com.smarthospital.backend.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smarthospital.backend.dto.BookingRequest;
import com.smarthospital.backend.dto.BookingResult;
import com.smarthospital.backend.entity.Appointment;
import com.smarthospital.backend.entity.Doctor;
import com.smarthospital.backend.entity.DoctorSchedule;
import com.smarthospital.backend.entity.Patient;
import com.smarthospital.backend.entity.QueueToken;
import com.smarthospital.backend.exception.DoctorNotFoundException;
import com.smarthospital.backend.exception.DoctorUnavailableException;
import com.smarthospital.backend.exception.DuplicateAppointmentException;
import com.smarthospital.backend.exception.InvalidAppointmentDateException;
import com.smarthospital.backend.exception.PatientNotFoundException;
import com.smarthospital.backend.repository.AppointmentRepository;
import com.smarthospital.backend.repository.DoctorRepository;
import com.smarthospital.backend.repository.DoctorScheduleRepository;
import com.smarthospital.backend.repository.PatientRepository;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorScheduleRepository doctorScheduleRepository;
    private final QueueTokenService queueTokenService;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            DoctorScheduleRepository doctorScheduleRepository,
            QueueTokenService queueTokenService) {

        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.doctorScheduleRepository = doctorScheduleRepository;
        this.queueTokenService = queueTokenService;
    }

    @Transactional
    public BookingResult bookAppointment(BookingRequest request) {

        // 1. Check appointment date
        if (request.getAppointmentDate().isBefore(LocalDate.now())) {
            throw new InvalidAppointmentDateException(
                    request.getAppointmentDate());
        }

        // 2. Find patient
        Patient patient = patientRepository
                .findById(request.getPatientId())
                .orElseThrow(() ->
                        new PatientNotFoundException(
                                request.getPatientId()));

        // 3. Find doctor
        Doctor doctor = doctorRepository
                .findById(request.getDoctorId())
                .orElseThrow(() ->
                        new DoctorNotFoundException(
                                request.getDoctorId()));

        // 4. Check doctor availability
        if (Boolean.FALSE.equals(doctor.getAvailable())) {
            throw new DoctorUnavailableException(
                    doctor.getId());
        }

        // 5. Get selected session
        String requestedSession = request.getSession();

        if (requestedSession == null
                || requestedSession.isBlank()) {

            throw new IllegalArgumentException(
                    "Session is required");
        }

        final String session =
                requestedSession.trim().toUpperCase();

        if (!session.equals("MORNING")
                && !session.equals("EVENING")) {

            throw new IllegalArgumentException(
                    "Session must be MORNING or EVENING");
        }

        // 6. Find doctor's schedule for selected date
        DayOfWeek day =
                request.getAppointmentDate().getDayOfWeek();

        String dayOfWeek = day.name();

        List<DoctorSchedule> schedules =
                doctorScheduleRepository
                        .findByDoctorIdAndDayOfWeek(
                                doctor.getId(),
                                dayOfWeek);

        if (schedules == null || schedules.isEmpty()) {

            throw new IllegalArgumentException(
                    "Doctor is not available on "
                            + dayOfWeek);
        }

        // 7. Find selected Morning / Evening schedule
        DoctorSchedule selectedSchedule =
                schedules.stream()
                        .filter(schedule -> {

                            LocalTime startTime =
                                    schedule.getStartTime();

                            if (session.equals("MORNING")) {

                                return startTime.isBefore(
                                        LocalTime.NOON);
                            }

                            return !startTime.isBefore(
                                    LocalTime.NOON);
                        })
                        .findFirst()
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Selected "
                                                + session
                                                + " session is not available for this doctor."));

        // 8. Backend decides appointment start time
        LocalTime appointmentTime =
                selectedSchedule.getStartTime();

        // 9. Check duplicate appointment
        boolean duplicateExists =
                appointmentRepository
                        .findByPatientIdAndAppointmentDate(
                                patient.getId(),
                                request.getAppointmentDate())
                        .stream()
                        .anyMatch(a ->
                                a.getDoctor()
                                        .getId()
                                        .equals(doctor.getId())
                                && a.getAppointmentTime()
                                        .equals(appointmentTime)
                                && "BOOKED".equals(
                                        a.getStatus())
                        );

        if (duplicateExists) {

            throw new DuplicateAppointmentException(
                    patient.getId(),
                    doctor.getId(),
                    request.getAppointmentDate(),
                    appointmentTime);
        }

        // 10. Check token limit
        long waitingTokens =
                queueTokenService.countWaiting(
                        doctor.getId(),
                        request.getAppointmentDate());

        if (waitingTokens >=
                selectedSchedule.getTokenLimit()) {

            throw new IllegalArgumentException(
                    session
                            + " session is full for this doctor.");
        }

        // 11. Create appointment
        Appointment appointment =
                new Appointment(
                        patient,
                        doctor,
                        request.getAppointmentDate(),
                        appointmentTime,
                        "BOOKED",
                        request.getReason()
                );

        appointment =
                appointmentRepository.save(
                        appointment);

        // 12. Generate queue token
        QueueToken token =
                queueTokenService.generateToken(
                        appointment,
                        doctor,
                        request.getAppointmentDate()
                );

        // 13. Return booking result
        return new BookingResult(
                appointment.getId(),
                patient.getId(),
                patient.getName(),
                doctor.getId(),
                doctor.getName(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime(),
                appointment.getStatus(),
                appointment.getReason(),
                token.getId(),
                token.getTokenNumber(),
                token.getStatus(),
                token.getQueueDate()
        );
    }

    @Transactional(readOnly = true)
    public List<Appointment> getAppointmentsByPatient(
            Long patientId) {

        List<Appointment> appointments =
                appointmentRepository
                        .findByPatientId(patientId);

        appointments.forEach(appointment -> {

            if (appointment.getPatient() != null) {
                appointment.getPatient().getId();
                appointment.getPatient().getName();
            }

            if (appointment.getDoctor() != null) {
                appointment.getDoctor().getId();
                appointment.getDoctor().getName();
            }
        });

        return appointments;
    }

    @Transactional(readOnly = true)
    public List<Appointment> getAppointmentsByDoctor(
            Long doctorId) {

        List<Appointment> appointments =
                appointmentRepository
                        .findByDoctorId(doctorId);

        appointments.forEach(appointment -> {

            if (appointment.getPatient() != null) {
                appointment.getPatient().getId();
                appointment.getPatient().getName();
            }

            if (appointment.getDoctor() != null) {
                appointment.getDoctor().getId();
                appointment.getDoctor().getName();
            }
        });

        return appointments;
    }

    @Transactional(readOnly = true)
    public List<Appointment> getAppointmentsByDoctorAndDate(
            Long doctorId,
            LocalDate date) {

        List<Appointment> appointments =
                appointmentRepository
                        .findByDoctorIdAndAppointmentDate(
                                doctorId,
                                date);

        appointments.forEach(appointment -> {

            if (appointment.getPatient() != null) {
                appointment.getPatient().getId();
                appointment.getPatient().getName();
            }

            if (appointment.getDoctor() != null) {
                appointment.getDoctor().getId();
                appointment.getDoctor().getName();
            }
        });

        return appointments;
    }

    @Transactional
    public Appointment cancelAppointment(
            Long appointmentId) {

        Appointment appointment =
                appointmentRepository
                        .findById(appointmentId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Appointment not found with id: "
                                                + appointmentId));

        appointment.setStatus("CANCELLED");

        appointment =
                appointmentRepository.save(
                        appointment);

        if (appointment.getPatient() != null) {
            appointment.getPatient().getId();
            appointment.getPatient().getName();
        }

        if (appointment.getDoctor() != null) {
            appointment.getDoctor().getId();
            appointment.getDoctor().getName();
            appointment.getDoctor().getSpecialization();
        }

        return appointment;
    }
}