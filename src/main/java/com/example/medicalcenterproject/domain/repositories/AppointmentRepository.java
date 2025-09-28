package com.example.medicalcenterproject.domain.repositories;

import com.example.medicalcenterproject.domain.entities.Appointment;
import com.example.medicalcenterproject.domain.enums.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientIdOrderByDateTimeDesc(Long patientId);
    List<Appointment> findByDoctorIdOrderByDateTimeAsc(Long doctorId);

    boolean existsByDoctorIdAndStatusAndDateTime(Long doctorId,
                                                 AppointmentStatus status,
                                                 LocalDateTime dateTime);

    List<Appointment> findByDoctorIdAndStatusAndDateTimeBetween(Long doctorId,
                                                                AppointmentStatus status,
                                                                LocalDateTime startOfDay,
                                                                LocalDateTime endOfDay);

//    long countByDate(LocalDate date);
}
