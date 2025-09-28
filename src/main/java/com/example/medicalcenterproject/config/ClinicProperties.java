package com.example.medicalcenterproject.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@ConfigurationProperties(prefix = "clinic")
public class ClinicProperties {
    private Map<String, String> hours;
    private Map<String, List<String>> doctors;

    public Map<String, String> getHours() { return hours; }
    public void setHours(Map<String, String> hours) { this.hours = hours; }

    public Map<String, List<String>> getDoctors() { return doctors; }
    public void setDoctors(Map<String, List<String>> doctors) { this.doctors = doctors; }
}
