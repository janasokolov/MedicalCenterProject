package com.example.medicalcenterproject.domain.services;

import com.example.medicalcenterproject.domain.dtos.AppointmentCreateDTO;
import com.example.medicalcenterproject.domain.dtos.AppointmentViewDTO;
import com.example.medicalcenterproject.domain.entities.Appointment;
import com.example.medicalcenterproject.domain.entities.User;
import com.example.medicalcenterproject.domain.enums.AppointmentStatus;
import com.example.medicalcenterproject.domain.repositories.AppointmentRepository;
import com.example.medicalcenterproject.domain.repositories.MedicalRecordRepository;
import com.example.medicalcenterproject.domain.repositories.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final MedicalRecordRepository medicalRecordRepository;

    public AppointmentService(AppointmentRepository appointmentRepository, UserRepository userRepository, MedicalRecordRepository medicalRecordRepository) {
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.medicalRecordRepository = medicalRecordRepository;
    }


    private static final LocalTime WORK_START = LocalTime.of(9, 0);
    private static final LocalTime WORK_END   = LocalTime.of(17, 0);


    @Transactional
    public void book(AppointmentCreateDTO dto, Long patientId) {
        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found."));
        User doctor = userRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found."));

        // (min=0, sec=0)
        LocalTime t = dto.getTime();
        if (t == null || t.getMinute() != 0 || t.getSecond() != 0 || t.getNano() != 0) {
            throw new IllegalArgumentException("Please choose a full-hour time (10:00, 11:00...).");
        }

        LocalDateTime start = LocalDateTime.of(dto.getDate(), t);

        if (start.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Cannot book in the past.");
        }

        if (t.isBefore(WORK_START) || t.isAfter(WORK_END.minusHours(1))) {
            throw new IllegalArgumentException("Outside working hours.");
        }

        boolean busy = appointmentRepository
                .existsByDoctorIdAndStatusAndDateTime(doctor.getId(),
                        AppointmentStatus.SCHEDULED, start);
        if (busy) {
            throw new IllegalStateException("Doctor already booked for that hour.");
        }

        var a = new Appointment()
                .setPatient(patient)
                .setDoctor(doctor)
                .setDateTime(start)
                .setStatus(AppointmentStatus.SCHEDULED);

        appointmentRepository.save(a);
    }

    @Transactional
    public List<AppointmentViewDTO> forPatient(Long patientId) {
        return appointmentRepository.findByPatientIdOrderByDateTimeDesc(patientId)
                .stream().map(this::toView).toList();
    }

    @Transactional
    public List<AppointmentViewDTO> forDoctor(Long doctorId) {
        return appointmentRepository.findByDoctorIdOrderByDateTimeAsc(doctorId)
                .stream().map(this::toView).toList();
    }

    @Transactional
    public void cancel(Long appointmentId, Long patientId) {
        Appointment a = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found."));
        if (!a.getPatient().getId().equals(patientId)) {
            throw new SecurityException("You can cancel only your own appointment.");
        }
        if (a.getStatus() == AppointmentStatus.DONE) {
            throw new IllegalStateException("Finished appointment cannot be cancelled.");
        }
        a.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(a);
    }

    @Transactional
    public void markDone(Long appointmentId, Long doctorId) {
        Appointment a = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found."));
        if (!a.getDoctor().getId().equals(doctorId)) {
            throw new SecurityException("Only the assigned doctor can mark as done.");
        }
        if (a.getStatus() == AppointmentStatus.CANCELLED) {
            throw new IllegalStateException("Cancelled appointment cannot be marked done.");
        }
        a.setStatus(AppointmentStatus.DONE);
        appointmentRepository.save(a);
    }

    @Transactional
    public List<LocalTime> getAvailableHours(Long doctorId, LocalDate date) {
        List<LocalTime> allSlots = new ArrayList<>();
        for (LocalTime s = WORK_START; !s.isAfter(WORK_END.minusHours(1)); s = s.plusHours(1)) {
            allSlots.add(s);
        }
        if (doctorId == null || date == null) {
            return allSlots;
        }

        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd   = date.plusDays(1).atStartOfDay().minusNanos(1);

        Set<LocalTime> taken = appointmentRepository
                .findByDoctorIdAndStatusAndDateTimeBetween(doctorId, AppointmentStatus.SCHEDULED, dayStart, dayEnd)
                .stream()
                .map(a -> a.getDateTime().toLocalTime().withMinute(0).withSecond(0).withNano(0))
                .collect(Collectors.toSet());

        return allSlots.stream().filter(s -> !taken.contains(s)).toList();
    }

    //helpers
    private AppointmentViewDTO toView(Appointment a) {
        return new AppointmentViewDTO()
                .setId(a.getId())
                .setDoctorName(displayName(a.getDoctor()))
                .setPatientName(displayName(a.getPatient()))
                .setStartAt(a.getDateTime())
                .setStatus(a.getStatus());
    }

    private String displayName(User u) {
        if (u == null) return "-";
        String fn = u.getFirstName(), ln = u.getLastName();
        if (fn != null && !fn.isBlank() && ln != null && !ln.isBlank()) return fn + " " + ln;
        return u.getUsername();
    }

}
