
package com.smarthospital.backend.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.smarthospital.backend.entity.Appointment;
import com.smarthospital.backend.entity.Doctor;
import com.smarthospital.backend.entity.QueueToken;
import com.smarthospital.backend.repository.QueueTokenRepository;

@Service
public class QueueTokenService {

    private final QueueTokenRepository queueTokenRepository;

    public QueueTokenService(QueueTokenRepository queueTokenRepository) {
        this.queueTokenRepository = queueTokenRepository;
    }

    // ---------------------------------------------------------------
    // Generate Token
    // ---------------------------------------------------------------

    @Transactional(propagation = Propagation.MANDATORY)
    public QueueToken generateToken(
            Appointment appointment,
            Doctor doctor,
            LocalDate queueDate) {

        int nextTokenNumber = queueTokenRepository
                .findTopByDoctorIdAndQueueDateOrderByTokenNumberDesc(
                        doctor.getId(),
                        queueDate)
                .map(last -> last.getTokenNumber() + 1)
                .orElse(1);

        QueueToken token = new QueueToken(
                appointment,
                doctor,
                queueDate,
                nextTokenNumber,
                "WAITING"
        );

        return queueTokenRepository.save(token);
    }

    // ---------------------------------------------------------------
    // Get Queue For Doctor
    // ---------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<QueueToken> getQueueForDoctor(
            Long doctorId,
            LocalDate queueDate) {

        List<QueueToken> tokens =
                queueTokenRepository
                        .findByDoctorIdAndQueueDateOrderByTokenNumberAsc(
                                doctorId,
                                queueDate);

        /*
         * Force lazy-loaded relationships to initialize
         * while the Hibernate session is still active.
         */
        for (QueueToken token : tokens) {

            if (token.getAppointment() != null) {

                token.getAppointment().getId();
                token.getAppointment().getAppointmentTime();

                if (token.getAppointment().getPatient() != null) {
                    token.getAppointment().getPatient().getId();
                    token.getAppointment().getPatient().getName();
                }
            }

            if (token.getDoctor() != null) {
                token.getDoctor().getId();
                token.getDoctor().getName();
            }
        }

        return tokens;
    }

    // ---------------------------------------------------------------
    // Get Token By Appointment
    // ---------------------------------------------------------------

    @Transactional(readOnly = true)
    public Optional<QueueToken> getTokenByAppointment(
            Long appointmentId) {

        return queueTokenRepository.findByAppointmentId(appointmentId);
    }

    // ---------------------------------------------------------------
    // Count Waiting Tokens
    // ---------------------------------------------------------------

    @Transactional(readOnly = true)
    public long countWaiting(
            Long doctorId,
            LocalDate queueDate) {

        return queueTokenRepository
                .countByDoctorIdAndQueueDateAndStatus(
                        doctorId,
                        queueDate,
                        "WAITING");
    }

    // ---------------------------------------------------------------
    // Check Active Token
    // ---------------------------------------------------------------

    @Transactional(readOnly = true)
    public boolean hasActiveToken(
            Long patientId,
            Long doctorId,
            LocalDate queueDate) {

        return queueTokenRepository
                .findByAppointmentPatientIdAndDoctorIdAndQueueDateAndStatusNotIn(
                        patientId,
                        doctorId,
                        queueDate,
                        List.of("CANCELLED", "COMPLETED"))
                .isPresent();
    }

    // ---------------------------------------------------------------
    // Update Token Status
    // ---------------------------------------------------------------

    @Transactional
    public QueueToken updateTokenStatus(
            Long tokenId,
            String newStatus) {

        QueueToken token =
                queueTokenRepository.findById(tokenId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "QueueToken not found with id: "
                                                + tokenId));

        token.setStatus(newStatus);

        return queueTokenRepository.save(token);
    }
}

