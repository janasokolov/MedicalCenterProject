package com.example.medicalcenterproject.config;

import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Pattern;

@Component
public class SpecialistResolver {

    private record Rule(Pattern p, String specialist) {}

    private final List<Rule> rules = List.of(
            new Rule(Pattern.compile("\\b(eczema|rash|itch|psoriasis|acne)\\b", Pattern.CASE_INSENSITIVE), "I suggest you dermatologist"),
            new Rule(Pattern.compile("\\b(hypertension|diabetes|chest pain|fatigue|fever)\\b", Pattern.CASE_INSENSITIVE),
                    "I suggest you consult an internal medicine doctor"),
            new Rule(Pattern.compile("\\b(child|baby|toddler|infant|fever in child|cough in child|ear pain|sore throat|vomiting|diarrhea|rash in child|growth delay)\\b", Pattern.CASE_INSENSITIVE),
                    "I suggest you consult a pediatrician" )
//            new Rule(Pattern.compile("\\b(cough|asthma|breath|lungs|bronchitis)\\b", Pattern.CASE_INSENSITIVE), "pulmonologist"),
//            new Rule(Pattern.compile("\\b(chest pain|arrhythmia|heart|blood pressure)\\b", Pattern.CASE_INSENSITIVE), "cardiologist"),
//            new Rule(Pattern.compile("\\b(stomach pain|heartburn|nausea|diarrhea|abdomen)\\b", Pattern.CASE_INSENSITIVE), "gastroenterologist"),
//            new Rule(Pattern.compile("\\b(headache|migraine|dizziness|tingling)\\b", Pattern.CASE_INSENSITIVE), "neurologist"),
//            new Rule(Pattern.compile("\\b(kidney|urine|urination|burning)\\b", Pattern.CASE_INSENSITIVE), "urologist"),
//            new Rule(Pattern.compile("\\b(injury|fracture|joint|knee|shoulder|orthop)\\b", Pattern.CASE_INSENSITIVE), "orthopedist"),
//            new Rule(Pattern.compile("\\b(cycle|pap test|gyneco|pregnan)\\b", Pattern.CASE_INSENSITIVE), "gynecologist"),
//            new Rule(Pattern.compile("\\b(eyes|vision|blurred|ophthal)\\b", Pattern.CASE_INSENSITIVE), "ophthalmologist"),
//            new Rule(Pattern.compile("\\b(ear|throat|nose|sinus|ent|orl)\\b", Pattern.CASE_INSENSITIVE), "ENT specialist"),
//            new Rule(Pattern.compile("\\b(thyroid|glucose|insulin|endocrin)\\b", Pattern.CASE_INSENSITIVE), "endocrinologist")
    );

    private final Pattern emergency = Pattern.compile(
            "\\b(severe pain|shortness of breath|trouble breathing|loss of consciousness|heavy bleeding|stroke|heart attack)\\b",
            Pattern.CASE_INSENSITIVE
    );

    public Optional<String> resolveSpecialist(String userText) {
        if (userText == null || userText.isBlank()) return Optional.empty();
        if (emergency.matcher(userText).find()) {
            return Optional.of("If symptoms are severe or urgent (e.g., severe pain, trouble breathing, heavy bleeding), call local emergency (e.g., 112) or go to the nearest ER.");
        }
        for (Rule r : rules) {
            if (r.p.matcher(userText).find()) return Optional.of(r.specialist());
        }
        return Optional.empty();
    }

}

