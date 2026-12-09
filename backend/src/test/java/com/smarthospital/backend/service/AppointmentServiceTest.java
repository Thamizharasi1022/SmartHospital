package com.smarthospital.backend.service;

import com.smarthospital.backend.dto.BookingRequest;
import com.smarthospital.backend.dto.BookingResult;
import com.smarthospital.backend.entity.Department;
import com.smarthospital.backend.entity.Doctor;
import com.smarthospital.backend.entity.DoctorSchedule;
import com.smarthospital.backend.entity.Hospital;
import com.smarthospital.backend.entity.Patient;
import com.smarthospital.backend.exception.DoctorNotFoundException;
import com.smarthospital.backend.exception.DoctorUnavailableException;
import com.smarthospital.backend.exception.DuplicateAppointmentException;
import com.smarthospital.backend.exception.InvalidAppointmentDateException;
import com.smarthospital.backend.exception.PatientNotFoundException;
import com.smarthospital.backend.repository.DepartmentRepository;
import com.smarthospital.backend.repository.DoctorRepository;
import com.smarthospital.backend.repository.DoctorScheduleRepository;
import com.smarthospital.backend.repository.HospitalRepository;
import com.smarthospital.backend.repository.PatientRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class AppointmentServiceTest {

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private HospitalRepository hospitalRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private DoctorScheduleRepository doctorScheduleRepository;

    @Autowired
    private PatientRepository patientRepository;

    private Patient patient;
    private Doctor doctorA;
    private Doctor doctorB;

    private LocalDate today;
    private LocalDate tomorrow;

    @BeforeEach
    void setUp() {

        today = LocalDate.now();
        tomorrow = today.plusDays(1);

        Hospital hospital = hospitalRepository.save(
                new Hospital(
                        "City Hospital",
                        "123 Main St",
                        "555-0100"
                )
        );

        Department dept = departmentRepository.save(
                new Department(
                        "Cardiology",
                        "Heart department",
                        hospital
                )
        );

        doctorA = doctorRepository.save(
                new Doctor(
                        "Dr. Alice",
                        "Cardiology",
                        "555-0001",
                        "alice@hospital.com",
                        true,
                        dept
                )
        );

        doctorB = doctorRepository.save(
                new Doctor(
                        "Dr. Bob",
                        "Neurology",
                        "555-0002",
                        "bob@hospital.com",
                        true,
                        dept
                )
        );

        patient = patientRepository.save(
                new Patient(
                        "John Doe",
                        "john@example.com",
                        "555-9999",
                        "hashedpassword",
                        null,
                        "Male"
                )
        );

        /*
         * Create Morning and Evening schedules
         * for every day of the week.
         *
         * Morning  : 10:00 AM - 1:00 PM
         * Evening  : 4:00 PM - 7:00 PM
         */
        createSchedulesForDoctor(doctorA);
        createSchedulesForDoctor(doctorB);
    }

    private void createSchedulesForDoctor(Doctor doctor) {

        for (DayOfWeek day : DayOfWeek.values()) {

            doctorScheduleRepository.save(
                    new DoctorSchedule(
                            doctor,
                            day.name(),
                            java.time.LocalTime.of(10, 0),
                            java.time.LocalTime.of(13, 0),
                            20
                    )
            );

            doctorScheduleRepository.save(
                    new DoctorSchedule(
                            doctor,
                            day.name(),
                            java.time.LocalTime.of(16, 0),
                            java.time.LocalTime.of(19, 0),
                            20
                    )
            );
        }
    }

    // ------------------------------------------------------------
    // T1 - Successful booking
    // ------------------------------------------------------------

    @Test
    @DisplayName("T1: Successful morning booking returns correct appointment and token")
    void successfulBooking_returnsCorrectResult() {

        BookingRequest req = new BookingRequest(
                patient.getId(),
                doctorA.getId(),
                tomorrow,
                "MORNING",
                null,
                "Chest pain"
        );

        BookingResult result =
                appointmentService.bookAppointment(req);

        assertThat(result.getAppointmentId()).isNotNull();

        assertThat(result.getPatientId())
                .isEqualTo(patient.getId());

        assertThat(result.getPatientName())
                .isEqualTo("John Doe");

        assertThat(result.getDoctorId())
                .isEqualTo(doctorA.getId());

        assertThat(result.getDoctorName())
                .isEqualTo("Dr. Alice");

        assertThat(result.getAppointmentDate())
                .isEqualTo(tomorrow);

        /*
         * Backend chooses Morning session start time.
         */
        assertThat(result.getAppointmentTime())
                .isEqualTo(java.time.LocalTime.of(10, 0));

        assertThat(result.getAppointmentStatus())
                .isEqualTo("BOOKED");

        assertThat(result.getReason())
                .isEqualTo("Chest pain");

        assertThat(result.getTokenId())
                .isNotNull();

        assertThat(result.getTokenNumber())
                .isEqualTo(1);

        assertThat(result.getTokenStatus())
                .isEqualTo("WAITING");

        assertThat(result.getQueueDate())
                .isEqualTo(tomorrow);
    }

    // ------------------------------------------------------------
    // T2 - Token numbers increment
    // ------------------------------------------------------------

    @Test
    @DisplayName("T2: Token numbers increment for same doctor and date")
    void tokenNumbers_incrementCorrectly_sameDoctorSameDate() {

        Patient patient2 = patientRepository.save(
                new Patient(
                        "Jane Smith",
                        "jane@example.com",
                        "555-8888",
                        "hashedpassword2",
                        null,
                        "Female"
                )
        );

        Patient patient3 = patientRepository.save(
                new Patient(
                        "Bob Brown",
                        "bob@example.com",
                        "555-7777",
                        "hashedpassword3",
                        null,
                        "Male"
                )
        );

        BookingResult r1 =
                appointmentService.bookAppointment(
                        new BookingRequest(
                                patient.getId(),
                                doctorA.getId(),
                                tomorrow,
                                "MORNING",
                                null,
                                "Reason 1"
                        )
                );

        BookingResult r2 =
                appointmentService.bookAppointment(
                        new BookingRequest(
                                patient2.getId(),
                                doctorA.getId(),
                                tomorrow,
                                "MORNING",
                                null,
                                "Reason 2"
                        )
                );

        BookingResult r3 =
                appointmentService.bookAppointment(
                        new BookingRequest(
                                patient3.getId(),
                                doctorA.getId(),
                                tomorrow,
                                "MORNING",
                                null,
                                "Reason 3"
                        )
                );

        assertThat(r1.getTokenNumber())
                .isEqualTo(1);

        assertThat(r2.getTokenNumber())
                .isEqualTo(2);

        assertThat(r3.getTokenNumber())
                .isEqualTo(3);
    }

    // ------------------------------------------------------------
    // T3 - New date token restarts
    // ------------------------------------------------------------

    @Test
    @DisplayName("T3: Token number restarts from 1 for new date")
    void tokenNumbers_restartFromOne_forNewDate() {

        Patient patient2 = patientRepository.save(
                new Patient(
                        "Jane Smith",
                        "jane@example.com",
                        "555-8888",
                        "hashedpassword2",
                        null,
                        "Female"
                )
        );

        LocalDate dayAfterTomorrow =
                tomorrow.plusDays(1);

        BookingResult day1Token1 =
                appointmentService.bookAppointment(
                        new BookingRequest(
                                patient.getId(),
                                doctorA.getId(),
                                tomorrow,
                                "MORNING",
                                null,
                                "Day 1 visit"
                        )
                );

        BookingResult day2Token1 =
                appointmentService.bookAppointment(
                        new BookingRequest(
                                patient2.getId(),
                                doctorA.getId(),
                                dayAfterTomorrow,
                                "MORNING",
                                null,
                                "Day 2 visit"
                        )
                );

        assertThat(day1Token1.getTokenNumber())
                .isEqualTo(1);

        assertThat(day2Token1.getTokenNumber())
                .isEqualTo(1);

        assertThat(day2Token1.getQueueDate())
                .isEqualTo(dayAfterTomorrow);
    }

    // ------------------------------------------------------------
    // T4 - Different doctor token restarts
    // ------------------------------------------------------------

    @Test
    @DisplayName("T4: Token number restarts from 1 for different doctor")
    void tokenNumbers_restartFromOne_forDifferentDoctor() {

        Patient patient2 = patientRepository.save(
                new Patient(
                        "Jane Smith",
                        "jane@example.com",
                        "555-8888",
                        "hashedpassword2",
                        null,
                        "Female"
                )
        );

        BookingResult tokenForDoctorA =
                appointmentService.bookAppointment(
                        new BookingRequest(
                                patient.getId(),
                                doctorA.getId(),
                                tomorrow,
                                "MORNING",
                                null,
                                "See Dr. Alice"
                        )
                );

        BookingResult tokenForDoctorB =
                appointmentService.bookAppointment(
                        new BookingRequest(
                                patient2.getId(),
                                doctorB.getId(),
                                tomorrow,
                                "MORNING",
                                null,
                                "See Dr. Bob"
                        )
                );

        assertThat(tokenForDoctorA.getTokenNumber())
                .isEqualTo(1);

        assertThat(tokenForDoctorB.getTokenNumber())
                .isEqualTo(1);

        assertThat(tokenForDoctorA.getDoctorId())
                .isNotEqualTo(tokenForDoctorB.getDoctorId());
    }

    // ------------------------------------------------------------
    // T5 - Duplicate appointment
    // ------------------------------------------------------------

    @Test
    @DisplayName("T5: Duplicate active appointment is rejected")
    void duplicateActiveAppointment_throwsDuplicateAppointmentException() {

        appointmentService.bookAppointment(
                new BookingRequest(
                        patient.getId(),
                        doctorA.getId(),
                        tomorrow,
                        "MORNING",
                        null,
                        "First visit"
                )
        );

        assertThatThrownBy(() ->
                appointmentService.bookAppointment(
                        new BookingRequest(
                                patient.getId(),
                                doctorA.getId(),
                                tomorrow,
                                "MORNING",
                                null,
                                "Duplicate"
                        )
                )
        )
        .isInstanceOf(DuplicateAppointmentException.class)
        .hasMessageContaining(
                patient.getId().toString()
        )
        .hasMessageContaining(
                doctorA.getId().toString()
        );
    }

    // ------------------------------------------------------------
    // T6 - Past date
    // ------------------------------------------------------------

    @Test
    @DisplayName("T6: Past appointment date is rejected")
    void pastDate_throwsInvalidAppointmentDateException() {

        LocalDate yesterday =
                today.minusDays(1);

        assertThatThrownBy(() ->
                appointmentService.bookAppointment(
                        new BookingRequest(
                                patient.getId(),
                                doctorA.getId(),
                                yesterday,
                                "MORNING",
                                null,
                                "Too late"
                        )
                )
        )
        .isInstanceOf(
                InvalidAppointmentDateException.class
        )
        .hasMessageContaining(
                yesterday.toString()
        );
    }

    // ------------------------------------------------------------
    // T7 - Unknown patient
    // ------------------------------------------------------------

    @Test
    @DisplayName("T7: Unknown patient is rejected")
    void unknownPatient_throwsPatientNotFoundException() {

        long nonExistentPatientId = 999_999L;

        assertThatThrownBy(() ->
                appointmentService.bookAppointment(
                        new BookingRequest(
                                nonExistentPatientId,
                                doctorA.getId(),
                                tomorrow,
                                "MORNING",
                                null,
                                "Ghost patient"
                        )
                )
        )
        .isInstanceOf(
                PatientNotFoundException.class
        )
        .hasMessageContaining(
                String.valueOf(
                        nonExistentPatientId
                )
        );
    }

    // ------------------------------------------------------------
    // T8 - Unknown doctor
    // ------------------------------------------------------------

    @Test
    @DisplayName("T8: Unknown doctor is rejected")
    void unknownDoctor_throwsDoctorNotFoundException() {

        long nonExistentDoctorId = 999_999L;

        assertThatThrownBy(() ->
                appointmentService.bookAppointment(
                        new BookingRequest(
                                patient.getId(),
                                nonExistentDoctorId,
                                tomorrow,
                                "MORNING",
                                null,
                                "Ghost doctor"
                        )
                )
        )
        .isInstanceOf(
                DoctorNotFoundException.class
        )
        .hasMessageContaining(
                String.valueOf(
                        nonExistentDoctorId
                )
        );
    }

    // ------------------------------------------------------------
    // T9 - Unavailable doctor
    // ------------------------------------------------------------

    @Test
    @DisplayName("T9: Unavailable doctor is rejected")
    void unavailableDoctor_throwsDoctorUnavailableException() {

        doctorA.setAvailable(false);

        doctorRepository.save(doctorA);

        assertThatThrownBy(() ->
                appointmentService.bookAppointment(
                        new BookingRequest(
                                patient.getId(),
                                doctorA.getId(),
                                tomorrow,
                                "MORNING",
                                null,
                                "Should fail"
                        )
                )
        )
        .isInstanceOf(
                DoctorUnavailableException.class
        )
        .hasMessageContaining(
                doctorA.getId().toString()
        );
    }
}