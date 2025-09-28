//package com.example.medicalcenterproject.domain.services;
//
//import com.example.medicalcenterproject.domain.dtos.MedicalRecordDTO;
//import com.example.medicalcenterproject.domain.entities.MedicalRecord;
//import com.example.medicalcenterproject.domain.entities.User;
//import com.example.medicalcenterproject.domain.repositories.MedicalRecordRepository;
//import jakarta.transaction.Transactional;
//import org.springframework.stereotype.Service;
//
//@Service
//public class MedicalRecordService {
//
//    private final MedicalRecordRepository medicalRecordRepository;
//
//    public MedicalRecordService(MedicalRecordRepository medicalRecordRepository) {
//        this.medicalRecordRepository = medicalRecordRepository;
//    }
//
//    @Transactional
//    public MedicalRecordDTO getForUserId(Long userId) {
//        MedicalRecord r = medicalRecordRepository.findByPatientId(userId)
//                .orElseThrow(() -> new IllegalStateException("Medical record not found."));
//        return new MedicalRecordDTO()
//                .setBloodType(emptyToUnknown(r.getBloodType()))
//                .setAllergies(emptyToNone(r.getAllergies()))
//                .setHistory(emptyToDash(r.getHistory()));
//    }
//
//    @Transactional
//    public void createIfMissingFor(User user) {
//        medicalRecordRepository.findByPatientId(user.getId()).orElseGet(() ->
//                medicalRecordRepository.save(new MedicalRecord()
//                        .setPatient(user)
//                        .setBloodType("Unknown")
//                        .setAllergies("")
//                        .setHistory(""))
//        );
//    }
//
//    @Transactional
//    public MedicalRecord getEntityForUserId(Long userId) {
//        return medicalRecordRepository.findByPatientId(userId)
//                .orElseThrow(() -> new IllegalStateException("Medical record not found."));
//    }
//
//    @Transactional
//    public MedicalRecord getOrCreateFor(User user) {
//        return medicalRecordRepository.findByPatientId(user.getId()).orElseGet(() ->
//                medicalRecordRepository.save(new MedicalRecord()
//                        .setPatient(user)
//                        .setBloodType("Unknown")
//                        .setAllergies("")
//                        .setHistory(""))
//        );
//    }
//
//    private String emptyToUnknown(String s){ return (s == null || s.isBlank()) ? "Unknown" : s; }
//    private String emptyToNone(String s){ return (s == null || s.isBlank()) ? "None" : s; }
//    private String emptyToDash(String s){ return (s == null || s.isBlank()) ? "—" : s; }
//}

package com.example.medicalcenterproject.domain.services;

import com.example.medicalcenterproject.domain.dtos.MedicalRecordDTO;
import com.example.medicalcenterproject.domain.entities.MedicalRecord;
import com.example.medicalcenterproject.domain.entities.User;
import com.example.medicalcenterproject.domain.repositories.MedicalRecordRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;

    public MedicalRecordService(MedicalRecordRepository medicalRecordRepository) {
        this.medicalRecordRepository = medicalRecordRepository;
    }

    @Transactional
    public MedicalRecordDTO getForUserId(Long userId) {
        MedicalRecord r = medicalRecordRepository.findByPatientId(userId)
                .orElseThrow(() -> new IllegalStateException("Medical record not found."));
        return new MedicalRecordDTO()
                .setBloodType(emptyToUnknown(r.getBloodType()))
                .setAllergies(emptyToNone(r.getAllergies()))
                .setHistory(emptyToDash(r.getHistory()));
    }

    @Transactional
    public void createIfMissingFor(User user) {
        medicalRecordRepository.findByPatientId(user.getId()).orElseGet(() ->
                medicalRecordRepository.save(new MedicalRecord()
                        .setPatient(user)
                        .setBloodType("Unknown")
                        .setAllergies("")
                        .setHistory(""))
        );
    }

    @Transactional
    public MedicalRecord getOrCreateFor(User user) {
        return medicalRecordRepository.findByPatientId(user.getId())
                .orElseGet(() -> medicalRecordRepository.save(
                        new MedicalRecord()
                                .setPatient(user)
                                .setBloodType("Unknown")
                                .setAllergies("")
                                .setHistory("")
                ));
    }

    private String emptyToUnknown(String s){ return (s == null || s.isBlank()) ? "Unknown" : s; }
    private String emptyToNone(String s){ return (s == null || s.isBlank()) ? "None" : s; }
    private String emptyToDash(String s){ return (s == null || s.isBlank()) ? "—" : s; }
}
