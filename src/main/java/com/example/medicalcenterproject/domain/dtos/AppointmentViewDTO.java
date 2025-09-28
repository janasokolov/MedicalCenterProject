package com.example.medicalcenterproject.domain.dtos;

import com.example.medicalcenterproject.domain.enums.AppointmentStatus;

import java.time.LocalDateTime;

public class AppointmentViewDTO {
    private Long id;
    private String doctorName;
    private String patientName;
    private LocalDateTime startAt;
    private AppointmentStatus status;

    public AppointmentViewDTO() {
    }

    public Long getId() {
        return id;
    }

    public AppointmentViewDTO setId(Long id) {
        this.id = id;
        return this;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public AppointmentViewDTO setDoctorName(String doctorName) {
        this.doctorName = doctorName;
        return this;
    }

    public String getPatientName() {
        return patientName;
    }

    public AppointmentViewDTO setPatientName(String patientName) {
        this.patientName = patientName;
        return this;
    }

    public LocalDateTime getStartAt() {
        return startAt;
    }

    public AppointmentViewDTO setStartAt(LocalDateTime startAt) {
        this.startAt = startAt;
        return this;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public AppointmentViewDTO setStatus(AppointmentStatus status) {
        this.status = status;
        return this;
    }
}

