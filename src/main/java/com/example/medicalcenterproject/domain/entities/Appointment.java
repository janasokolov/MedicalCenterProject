package com.example.medicalcenterproject.domain.entities;

import com.example.medicalcenterproject.domain.enums.AppointmentStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
public class Appointment extends BaseEntity{

    @Column(nullable = false)
    private LocalDateTime dateTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentStatus status;

    @ManyToOne(optional = false)
    @JoinColumn(name = "patient_id")
    private User patient;

    @ManyToOne(optional = false)
    @JoinColumn(name = "doctor_id")
    private User doctor;

    @OneToOne(mappedBy = "appointment", cascade = CascadeType.ALL)
    private Prescription prescription;

    @ManyToOne
    @JoinColumn(name = "medical_record_id")
    private MedicalRecord medicalRecord;

    public Appointment() {
    }

    public MedicalRecord getMedicalRecord() {
        return medicalRecord;
    }

    public Appointment setMedicalRecord(MedicalRecord medicalRecord) {
        this.medicalRecord = medicalRecord;
        return this;
    }

    public Prescription getPrescription() {
        return prescription;
    }

    public Appointment setPrescription(Prescription prescription) {
        this.prescription = prescription;
        return this;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public Appointment setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
        return this;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public Appointment setStatus(AppointmentStatus status) {
        this.status = status;
        return this;
    }

    public User getPatient() {
        return patient;
    }

    public Appointment setPatient(User patient) {
        this.patient = patient;
        return this;
    }

    public User getDoctor() {
        return doctor;
    }

    public Appointment setDoctor(User doctor) {
        this.doctor = doctor;
        return this;
    }
}
