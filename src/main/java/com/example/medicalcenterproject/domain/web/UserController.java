package com.example.medicalcenterproject.domain.web;

import com.example.medicalcenterproject.domain.entities.MedicalRecord;
import com.example.medicalcenterproject.domain.entities.User;
import com.example.medicalcenterproject.domain.enums.Role;
import com.example.medicalcenterproject.domain.services.MedicalRecordService;
import com.example.medicalcenterproject.domain.services.PrescriptionService;
import com.example.medicalcenterproject.domain.services.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Slf4j
@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final MedicalRecordService medicalRecordService;

    private final PrescriptionService prescriptionService;


    @GetMapping("/profile")
    public String profile(Model model, HttpSession session) {
        Long uid = (Long) session.getAttribute("uid");
        if (uid == null) throw new RuntimeException("Please login first.");

        User user = userService.getById(uid);
        MedicalRecord record = medicalRecordService.getOrCreateFor(user);

        var prescriptions = prescriptionService.findAllForPatient(uid);

        boolean isPatient = user.getRoles() != null && user.getRoles().contains(Role.PATIENT);

        log.info("PROFILE uid={}, roles={}, rxCount={}", uid, user.getRoles(), prescriptions.size());

        model.addAttribute("user", user);
        model.addAttribute("record", record);
        model.addAttribute("prescriptions", prescriptions);
        model.addAttribute("count", prescriptions.size());
        model.addAttribute("isPatient", isPatient);

        return "profile";
    }
}
