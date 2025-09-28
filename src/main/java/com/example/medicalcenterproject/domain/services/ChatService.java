//package com.example.medicalcenterproject.domain.services;
//
//import com.openai.client.OpenAIClient;
//import com.openai.models.ChatModel;
//import com.openai.models.chat.completions.ChatCompletion;
//import com.openai.models.chat.completions.ChatCompletionCreateParams;
//import org.springframework.stereotype.Service;
//
//@Service
//public class ChatService {
//
//    private static final String SYSTEM_PROMPT =
//            "You are Healthcare Medical Center's virtual assistant. " +
//                    "Be concise and friendly. Help with clinic information, working hours, " +
//                    "and appointment booking guidance. Do NOT provide diagnoses or individualized " +
//                    "medical advice. If symptoms are described, advise contacting a doctor or " +
//                    "emergency services as appropriate.";
//
//    private final OpenAIClient client;
//
//    public ChatService(OpenAIClient client) {
//        this.client = client;
//    }
//
//    public String reply(String userMessage) {
//        ChatCompletionCreateParams params = ChatCompletionCreateParams.builder()
//                .model("gpt-4o-mini")
//                .temperature(0.2)
//                .addSystemMessage(SYSTEM_PROMPT)
//                .addUserMessage(userMessage)
//                .build();
//
//        ChatCompletion cc = client.chat().completions().create(params);
//
//        if (cc.choices() == null || cc.choices().isEmpty() || cc.choices().get(0).message() == null) {
//            return "";
//        }
//        return cc.choices().get(0).message().content().orElse("");
//    }
//
//}

// src/main/java/com/example/medicalcenterproject/domain/services/ChatService.java
package com.example.medicalcenterproject.domain.services;

import com.example.medicalcenterproject.config.ClinicData;
import com.example.medicalcenterproject.config.DoctorDirectory;
import com.example.medicalcenterproject.config.SpecialistResolver;
import com.example.medicalcenterproject.config.UnitResolver;
import com.openai.client.OpenAIClient;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class ChatService {

    private static final String SYSTEM_PROMPT = """
        You are the virtual assistant for Healthcare Medical Center.
        Respond in the user's language; default to English. Be concise (max 4 short sentences).
        You can provide clinic information, list doctors by department, suggest a specialist from general keywords (no diagnosis),
        and explain how to book. Never provide diagnoses or medications. For urgent symptoms, advise calling local emergency (e.g., 112) or visiting the ER.
        When suggesting a specialist, add: "A doctor’s examination is required for personalized advice."
        """;

    private final OpenAIClient client;
    private final ClinicData clinicData;
    private final DoctorDirectory doctorDirectory;
    private final SpecialistResolver specialistResolver;
    private final UnitResolver unitResolver;

    private final Pattern doctorAskPattern = Pattern.compile(
            "\\b(which|who|available|have|list|looking for|find)\\b.*\\b(doctor|doctors|physician|specialist)\\b"
                    + "|" +
                    "\\b(doctor|doctors|specialist)\\b.*\\b(which|who|available|have|list)\\b",
            Pattern.CASE_INSENSITIVE
    );

    private final Pattern hoursPattern = Pattern.compile(
            "\\b(working hours|hours|open|opening|when do you work|until what time)\\b",
            Pattern.CASE_INSENSITIVE
    );

    public ChatService(OpenAIClient client,
                       ClinicData clinicData,
                       DoctorDirectory doctorDirectory,
                       SpecialistResolver specialistResolver,
                       UnitResolver unitResolver) {
        this.client = client;
        this.clinicData = clinicData;
        this.doctorDirectory = doctorDirectory;
        this.specialistResolver = specialistResolver;
        this.unitResolver = unitResolver;
    }

    public String reply(String userMessage) {
        String msg = userMessage == null ? "" : userMessage.trim();
        if (msg.isBlank()) return "";

        // --- A) DOCTOR LISTING: "which dermatologist do you have" etc.
        var unitOptA = unitResolver.resolveUnit(msg);
        if (doctorAskPattern.matcher(msg).find() && unitOptA.isPresent()) {
            String unit = unitOptA.get();
            var docs = doctorDirectory.getDoctors(unit).orElse(List.of());
            if (!docs.isEmpty()) {
                return "Here are our " + unit + " doctors:\n- " + String.join("\n- ", docs)
                        + "\nWould you like to book with one of them?";
            }
            return "We currently don’t have named doctors listed for " + unit
                    + ". I can connect you to reception for booking or more details.";
        }

        // --- B) BARE UNIT: user just types "dermatologist"/"dermatology"
        var unitOptB = unitResolver.resolveUnit(msg);
        if (unitOptB.isPresent() && !hoursPattern.matcher(msg).find()) {
            String unit = unitOptB.get();
            String hours = clinicData.getHours(unit).orElse(clinicData.getDefaultHours());
            var docs = doctorDirectory.getDoctors(unit).orElse(List.of());
            String doctorsPart = docs.isEmpty()
                    ? "Doctors: please contact reception for names and booking."
                    : "Doctors:\n- " + String.join("\n- ", docs);
            return capitalize(unit) + " —\n• Working hours: " + hours +
                    "\n• " + doctorsPart +
                    "\nWould you like to book an appointment?";
        }

        // --- C) WORKING HOURS
        if (hoursPattern.matcher(msg).find()) {
            var unitOpt = unitResolver.resolveUnit(msg);
            if (unitOpt.isPresent() && !"general".equals(unitOpt.get())) {
                String unit = unitOpt.get();
                String hours = clinicData.getHours(unit).orElse(clinicData.getDefaultHours());
                return "Working hours for " + unit + ": " + hours + ". Do you need the booking phone number?";
            } else {
                return "General working hours: " + clinicData.getDefaultHours()
                        + ". If you need a specific department, tell me which one.";
            }
        }

        // --- D) SPECIALIST SUGGESTION (symptoms → specialist)
        var specialist = specialistResolver.resolveSpecialist(msg);
        if (specialist.isPresent()) {
            var s = specialist.get().toLowerCase(Locale.ROOT);
            if (s.contains("emergency") || s.contains("112") || s.contains("er")) {
                return specialist.get();
            }
            return "Suggested specialist: " + specialist.get()
                    + ". A doctor’s examination is required for personalized advice. "
                    + "Would you like to see working hours or booking options?";
        }

        // --- E) FALLBACK → OpenAI
        ChatCompletionCreateParams params = ChatCompletionCreateParams.builder()
                .model("gpt-4o-mini")
                .temperature(0.2)
                .addSystemMessage(SYSTEM_PROMPT)
                .addUserMessage(msg)
                .build();

        ChatCompletion cc = client.chat().completions().create(params);
        if (cc.choices() == null || cc.choices().isEmpty() || cc.choices().get(0).message() == null) {
            return "Sorry, I’m having trouble right now. Please try again in a moment.";
        }
        return cc.choices().get(0).message().content().orElse("");
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0,1).toUpperCase() + s.substring(1);
    }
}


