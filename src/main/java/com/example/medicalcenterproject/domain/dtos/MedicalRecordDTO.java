package com.example.medicalcenterproject.domain.dtos;

public class MedicalRecordDTO {

    private String bloodType;
    private String history;
    private String allergies;

    public MedicalRecordDTO() {
    }

    public String getBloodType() {
        return bloodType;
    }

    public MedicalRecordDTO setBloodType(String bloodType) {
        this.bloodType = bloodType;
        return this;
    }

    public String getHistory() {
        return history;
    }

    public MedicalRecordDTO setHistory(String history) {
        this.history = history;
        return this;
    }

    public String getAllergies() {
        return allergies;
    }

    public MedicalRecordDTO setAllergies(String allergies) {
        this.allergies = allergies;
        return this;
    }
}
