package com.example.medicalcenterproject.domain.web;

import com.example.medicalcenterproject.domain.dtos.PrescriptionFormDTO;
import com.example.medicalcenterproject.domain.entities.Appointment;
import com.example.medicalcenterproject.domain.entities.Prescription;
import com.example.medicalcenterproject.domain.entities.User;
import com.example.medicalcenterproject.domain.enums.AppointmentStatus;
import com.example.medicalcenterproject.domain.services.PrescriptionService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/prescription")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService rxService) {
        this.prescriptionService = rxService;
    }

    // ========= GET /prescription/{appointmentId}
    @GetMapping("/{appointmentId}")
    public String viewByAppointment(@PathVariable Long appointmentId,
                                    HttpSession session,
                                    Model model) {
        Long uid = requireUid(session);

        prescriptionService.assertCanView(appointmentId, uid);

        Appointment appt = prescriptionService.requireAppointment(appointmentId);
        Prescription prescription  = prescriptionService.getByAppointmentId(appointmentId);
        boolean isDoctor = prescriptionService.isDoctorForAppointment(uid, appt);

        populateModel(model, appt, prescription, isDoctor);
        return "prescription";
    }

    @GetMapping("/id/{id}")
    public String viewByRxId(@PathVariable Long id,
                             HttpSession session,
                             Model model) {
        Long uid = requireUid(session);

        Prescription rx = prescriptionService.requireById(id);
        Appointment appt = rx.getAppointment();

        prescriptionService.assertCanView(appt.getId(), uid);

        boolean isDoctor = prescriptionService.isDoctorForAppointment(uid, appt);
        populateModel(model, appt, rx, isDoctor);
        return "prescription";
    }


    @PostMapping
    public String save(@RequestParam Long appointmentId,
                       @Valid @ModelAttribute("form") PrescriptionFormDTO form,
                       BindingResult br,
                       RedirectAttributes ra,
                       HttpSession session) {
        Long uid = requireUid(session);

        if (br.hasErrors()) {
            ra.addFlashAttribute("org.springframework.validation.BindingResult.form", br);
            ra.addFlashAttribute("form", form);
            ra.addFlashAttribute("error", "Please fill the description (min 5 chars).");
            return "redirect:/prescription/" + appointmentId;
        }

        try {
            prescriptionService.upsert(appointmentId, uid, form);
            ra.addFlashAttribute("msg", "Prescription saved.");
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/prescription/" + appointmentId;
    }

    // helpers

    private void populateModel(Model model, Appointment appt, Prescription rx, boolean isDoctor) {
        model.addAttribute("appointmentId", appt.getId());
        model.addAttribute("appointmentStatus", appt.getStatus());
        model.addAttribute("patientName", fullName(appt.getPatient()));
        model.addAttribute("doctorName", doctorLabel(appt.getDoctor()));
        model.addAttribute("isDoctor", isDoctor);

        // can be null
        model.addAttribute("prescription", rx);

        String desc = (rx == null || rx.getDescription() == null) ? "" : rx.getDescription().trim();
        model.addAttribute("form", new PrescriptionFormDTO().setDescription(desc));

        // update
        model.addAttribute("canEdit", isDoctor && appt.getStatus() == AppointmentStatus.DONE);
    }

    private Long requireUid(HttpSession s) {
        Long uid = (Long) s.getAttribute("uid");
        if (uid == null) throw new RuntimeException("Please login first.");
        return uid;
    }

    private String fullName(User u) {
        if (u == null) return "—";
        String f = u.getFirstName() == null ? "" : u.getFirstName().trim();
        String l = u.getLastName() == null ? "" : u.getLastName().trim();
        String both = (f + " " + l).trim();
        return both.isEmpty() ? (u.getUsername() != null ? u.getUsername() : "—") : both;
    }

    private String doctorLabel(User d) {
        String name = fullName(d);
        return name.equals("—") ? "—" : "Dr " + name;
    }
}
