package com.example.medicalcenterproject.domain.entities;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "medical_record")
public class MedicalRecord extends BaseEntity{

    @Column(name = "blood_type", nullable = false)
    private String bloodType;

    @Column
    private String allergies;

    @Column
    private String history;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false, unique = true)
    private User patient;

    @OneToMany(mappedBy = "medicalRecord", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Appointment> appointments;

    @OneToMany(mappedBy = "medicalRecord", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Prescription> prescriptions;

    public MedicalRecord() {
    }

    public String getBloodType() {
        return bloodType;
    }

    public MedicalRecord setBloodType(String bloodType) {
        this.bloodType = bloodType;
        return this;
    }

    public String getAllergies() {
        return allergies;
    }

    public MedicalRecord setAllergies(String allergies) {
        this.allergies = allergies;
        return this;
    }

    public String getHistory() {
        return history;
    }

    public MedicalRecord setHistory(String history) {
        this.history = history;
        return this;
    }

    public User getPatient() {
        return patient;
    }

    public MedicalRecord setPatient(User patient) {
        this.patient = patient;
        return this;
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }

    public MedicalRecord setAppointments(List<Appointment> appointments) {
        this.appointments = appointments;
        return this;
    }

    public List<Prescription> getPrescriptions() {
        return prescriptions;
    }

    public MedicalRecord setPrescriptions(List<Prescription> prescriptions) {
        this.prescriptions = prescriptions;
        return this;
    }
}
