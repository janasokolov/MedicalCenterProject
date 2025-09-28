package com.example.medicalcenterproject.domain.web;

import com.example.medicalcenterproject.domain.services.PasswordResetService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class PasswordController {

    private final PasswordResetService resetService;

    public PasswordController(PasswordResetService resetService) {
        this.resetService = resetService;
    }

    @GetMapping("/forgot-password")
    public String forgotPage(Model model) {
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgotSubmit(@RequestParam String email, RedirectAttributes ra) {
        resetService.requestReset(email);
        ra.addFlashAttribute("msg", "If the email exists, a reset link has been sent.");
        return "redirect:/auth/forgot-password";
    }

    @GetMapping("/reset-password")
    public String resetPage(@RequestParam(required = false) String token,
                            Model model,
                            RedirectAttributes ra) {
        if (token == null || token.isBlank()) {
            ra.addFlashAttribute("error", "Reset link is invalid or expired. Please request a new one.");
            return "redirect:/auth/forgot-password";
        }
        model.addAttribute("token", token);
        return "auth/reset-password";
    }

    @PostMapping("/reset-password")
    public String resetSubmit(@RequestParam String token,
                              @RequestParam String password,
                              @RequestParam String confirm,
                              RedirectAttributes ra) {
        if (!password.equals(confirm) || password.length() < 6) {
            ra.addFlashAttribute("error", "Passwords must match (min 6 chars).");
            ra.addFlashAttribute("token", token);
            return "redirect:/auth/reset-password?token=" + token;
        }
        try {
            resetService.reset(token, password);
            ra.addFlashAttribute("msg", "Password changed. You can login now.");
            return "redirect:/auth/login";
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/auth/forgot-password";
        }
    }
}


