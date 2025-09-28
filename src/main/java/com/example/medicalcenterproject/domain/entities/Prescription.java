package com.example.medicalcenterproject.domain.entities;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "prescriptions")
public class Prescription extends BaseEntity{

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column
    private LocalDate issuedAt;

    @OneToOne
    @JoinColumn(name = "appointment_id", nullable = false)
    private Appointment appointment;

    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    @ManyToOne
    @JoinColumn(name = "medical_record_id")
    private MedicalRecord medicalRecord;

    public Prescription() {
    }

    public MedicalRecord getMedicalRecord() {
        return medicalRecord;
    }

    public Prescription setMedicalRecord(MedicalRecord medicalRecord) {
        this.medicalRecord = medicalRecord;
        return this;
    }


    public String getDescription() {
        return description;
    }

    public Prescription setDescription(String description) {
        this.description = description;
        return this;
    }

    public LocalDate getIssuedAt() {
        return issuedAt;
    }

    public Prescription setIssuedAt(LocalDate issuedAt) {
        this.issuedAt = issuedAt;
        return this;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public Prescription setAppointment(Appointment appointment) {
        this.appointment = appointment;
        return this;
    }

    public User getPatient() {
        return patient;
    }

    public Prescription setPatient(User patient) {
        this.patient = patient;
        return this;
    }
}
