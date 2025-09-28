package com.example.medicalcenterproject.domain.web;

import com.example.medicalcenterproject.domain.dtos.AppointmentCreateDTO;
import com.example.medicalcenterproject.domain.entities.User;
import com.example.medicalcenterproject.domain.enums.Role;
import com.example.medicalcenterproject.domain.repositories.UserRepository;
import com.example.medicalcenterproject.domain.services.AppointmentService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/appointments")

public class AppointmentController extends BaseController{

    private final AppointmentService appointmentService;
    private final UserRepository userRepository;

    public AppointmentController(AppointmentService appointmentService, UserRepository userRepository) {
        this.appointmentService = appointmentService;
        this.userRepository = userRepository;
    }

    private Long requireUid(HttpSession s) {
        Long uid = (Long) s.getAttribute("uid");
        if (uid == null) throw new RuntimeException("Please login first.");
        return uid;
    }


    @GetMapping("/new")
    public ModelAndView newAppointment(
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            ModelAndView mav
    ) {

        if (doctorId != null && date != null) {
            mav.addObject("availableHours", appointmentService.getAvailableHours(doctorId, date));
        } else {
            mav.addObject("availableHours", List.of());
        }

        AppointmentCreateDTO form = new AppointmentCreateDTO()
                .setDoctorId(doctorId)
                .setDate(date);
        mav.addObject("form", form);

        return super.view("appointments/new", mav);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") AppointmentCreateDTO form,
                         BindingResult br,
                         RedirectAttributes ra,
                         HttpSession session) {
        if (br.hasErrors()) {
            ra.addFlashAttribute("org.springframework.validation.BindingResult.form", br);
            ra.addFlashAttribute("error", "Please fill required fields.");
            ra.addFlashAttribute("form", form);
            return "redirect:/appointments/new";
        }
        try {
            appointmentService.book(form, requireUid(session));
            return "redirect:/appointments/patient";
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("form", form);
            String back = "/appointments/new";
            if (form.getDoctorId() != null || form.getDate() != null) {
                back += "?";
                if (form.getDoctorId() != null) back += "doctorId=" + form.getDoctorId();
                if (form.getDate() != null) {
                    back += (back.endsWith("?") ? "" : "&") + "date=" + form.getDate();
                }
            }
            return "redirect:" + back;
        }
    }


    @GetMapping("/patient")
    public ModelAndView patientAppointments(HttpSession session, ModelAndView mav) {
        mav.addObject("items", appointmentService.forPatient(requireUid(session)));
        return super.view("appointments/patient", mav);
    }

    @GetMapping("/doctor")
    public ModelAndView doctorInbox(HttpSession session, ModelAndView mav) {
        mav.addObject("items", appointmentService.forDoctor(requireUid(session)));
        return super.view("appointments/doctor", mav); // <<< ime templejta
    }


    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, HttpSession session) {
        appointmentService.cancel(id, requireUid(session));
        return "redirect:/appointments/patient";
    }


    @PostMapping("/{id}/done")
    public String done(@PathVariable Long id, HttpSession session) {
        appointmentService.markDone(id, requireUid(session));
        return "redirect:/appointments/doctor";
    }


    @ModelAttribute("doctors")
    public List<User> doctors() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRoles() != null && u.getRoles().contains(Role.DOCTOR))
                .toList();
    }


    @ModelAttribute("form")
    public AppointmentCreateDTO emptyForm() {
        return new AppointmentCreateDTO();
    }
}
