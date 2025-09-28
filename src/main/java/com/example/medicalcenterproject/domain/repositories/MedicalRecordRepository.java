package com.example.medicalcenterproject.domain.repositories;

import com.example.medicalcenterproject.domain.entities.MedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {

    Optional<MedicalRecord> findByPatientId(Long patientId);
    Optional<MedicalRecord> findByPatientUsername(String username);

}
