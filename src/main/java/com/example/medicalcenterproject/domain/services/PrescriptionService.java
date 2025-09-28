package com.example.medicalcenterproject.domain.services;

import com.example.medicalcenterproject.domain.dtos.PrescriptionFormDTO;
import com.example.medicalcenterproject.domain.entities.Appointment;
import com.example.medicalcenterproject.domain.entities.MedicalRecord;
import com.example.medicalcenterproject.domain.entities.Prescription;
import com.example.medicalcenterproject.domain.entities.User;
import com.example.medicalcenterproject.domain.enums.AppointmentStatus;
import com.example.medicalcenterproject.domain.repositories.AppointmentRepository;
import com.example.medicalcenterproject.domain.repositories.PrescriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PrescriptionService {

    private final PrescriptionRepository rxRepo;
    private final AppointmentRepository apptRepo;
    private final MedicalRecordService medicalRecordService;

    public PrescriptionService(PrescriptionRepository rxRepo,
                               AppointmentRepository apptRepo,
                               MedicalRecordService medicalRecordService) {
        this.rxRepo = rxRepo;
        this.apptRepo = apptRepo;
        this.medicalRecordService = medicalRecordService;
    }

    public Prescription getByAppointmentId(Long apptId) {
        return rxRepo.findByAppointmentId(apptId).orElse(null);
    }

    public Appointment requireAppointment(Long apptId) {
        return apptRepo.findById(apptId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found."));
    }

    public void assertCanView(Long apptId, Long uid) {
        Appointment a = requireAppointment(apptId);
        User patient = a.getPatient();
        User doctor  = a.getDoctor();
        if ((patient == null || !patient.getId().equals(uid)) &&
                (doctor  == null || !doctor.getId().equals(uid))) {
            throw new IllegalStateException("Not allowed to view this prescription.");
        }
    }

    @Transactional
    public void upsert(Long apptId, Long doctorUid, PrescriptionFormDTO dto) {
        Appointment a = requireAppointment(apptId);

        if (a.getDoctor() == null || !a.getDoctor().getId().equals(doctorUid)) {
            throw new IllegalStateException("Only the assigned doctor can write the prescription.");
        }
        if (a.getStatus() != AppointmentStatus.DONE) {
            throw new IllegalStateException("Prescription can be written only after the visit is DONE.");
        }

        Prescription rx = rxRepo.findByAppointmentId(apptId).orElseGet(Prescription::new);
        if (rx.getId() == null) {
            rx.setAppointment(a);
            rx.setPatient(a.getPatient());
            MedicalRecord mr = medicalRecordService.getOrCreateFor(a.getPatient());
            rx.setMedicalRecord(mr);
            rx.setIssuedAt(LocalDate.now());
        }

        rx.setDescription(dto.getDescription().trim());
        rxRepo.save(rx);
    }

    public boolean isDoctorForAppointment(Long uid, Appointment a) {
        return a.getDoctor() != null && a.getDoctor().getId().equals(uid);
    }

    @Transactional(readOnly = true)
    public List<Prescription> findAllForPatient(Long patientId) {
//        return rxRepo.findAllByPatientIdOrderByIssuedAtDesc(patientId);
         return rxRepo.findAllForPatientFetch(patientId);
    }

    @Transactional(readOnly = true)
    public Prescription requireById(Long id) {
        return rxRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Prescription not found."));
    }


}
