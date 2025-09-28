package com.example.medicalcenterproject.domain.repositories;

import com.example.medicalcenterproject.domain.entities.Prescription;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    Optional<Prescription> findByAppointmentId(Long appointmentId);
    boolean existsByAppointmentId(Long appointmentId);

//    @EntityGraph(attributePaths = {"appointment", "appointment.doctor", "patient"})
//    List<Prescription> findAllByPatientIdOrderByIssuedAtDesc(Long patientId);

    @EntityGraph(attributePaths = {"appointment", "appointment.doctor", "patient"})
    List<Prescription> findAllByPatient_IdOrderByIssuedAtDesc(Long patientId);

    @Query("select p from Prescription p " +
            "join fetch p.appointment a " +
            "join fetch a.doctor d " +
            "join fetch p.patient pat " +
            "where pat.id = :patientId " +
            "order by p.issuedAt desc")
    List<Prescription> findAllForPatientFetch(Long patientId);
}
