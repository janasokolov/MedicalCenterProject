package com.example.medicalcenterproject.domain.dtos;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public class AppointmentCreateDTO {
    @NotNull
    private Long doctorId;

    @NotNull
    private LocalDate date;

    @NotNull
    private LocalTime time;

    public AppointmentCreateDTO() {
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public AppointmentCreateDTO setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
        return this;
    }

    public LocalDate getDate() {
        return date;
    }

    public AppointmentCreateDTO setDate(LocalDate date) {
        this.date = date;
        return this;
    }

    public LocalTime getTime() {
        return time;
    }

    public AppointmentCreateDTO setTime(LocalTime time) {
        this.time = time;
        return this;
    }

}
