package com.example.medicalcenterproject.config;

import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class ClinicData {
    private final Map<String, String> hoursByUnit;

    public ClinicData(ClinicProperties props) {
        this.hoursByUnit = props.getHours() != null ? props.getHours() : Map.of();
    }

    public Optional<String> getHours(String unitKey) {
        if (unitKey == null) return Optional.empty();
        return Optional.ofNullable(hoursByUnit.get(unitKey.toLowerCase()));
    }

    public String getDefaultHours() {
        return hoursByUnit.getOrDefault("general", "Not available");
    }

    public Set<String> units() {
        return hoursByUnit.keySet();
    }
}
