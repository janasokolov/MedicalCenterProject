package com.example.medicalcenterproject.config;

import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Configuration
public class DoctorDirectory {
    private final Map<String, List<String>> doctorsByUnit;

    public DoctorDirectory(ClinicProperties props) {
        this.doctorsByUnit = props.getDoctors() != null ? props.getDoctors() : Map.of();
    }

    public Optional<List<String>> getDoctors(String unitKey) {
        if (unitKey == null) return Optional.empty();
        return Optional.ofNullable(doctorsByUnit.get(unitKey.toLowerCase()));
    }

    public Set<String> units() {
        return doctorsByUnit.keySet();
    }
}
