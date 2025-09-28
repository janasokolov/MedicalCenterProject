package com.example.medicalcenterproject.domain.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PrescriptionFormDTO {

    @NotBlank
    @Size(min = 5, max = 5000)
    private String description;

    public String getDescription() {
        return description;
    }

    public PrescriptionFormDTO setDescription(String description) {
        this.description = description;
        return this;
    }

    public PrescriptionFormDTO() {
    }
}
