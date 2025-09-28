package com.example.medicalcenterproject.config;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

@Component
public class UnitResolver {

    private final Map<String, Pattern> unitPatterns = Map.of(
            "dermatology",   Pattern.compile("\\b(dermatolog[a-z]*|dermatology|skin)\\b", Pattern.CASE_INSENSITIVE),
            "internal medicine", Pattern.compile("\\b(internal[a-z]*|internalmedicine)\\b", Pattern.CASE_INSENSITIVE),
            "pediatry", Pattern.compile("\\b(preditry[a-z]*|pediatry)\\b", Pattern.CASE_INSENSITIVE)
    );

    public Optional<String> resolveUnit(String userText) {
        if (userText == null || userText.isBlank()) return Optional.empty();
        String t = userText.toLowerCase(Locale.ROOT);
        for (var e : unitPatterns.entrySet()) {
            if (e.getValue().matcher(t).find()) return Optional.of(e.getKey());
        }
        return Optional.empty();
    }
}

