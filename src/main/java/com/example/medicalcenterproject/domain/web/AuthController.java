package com.example.medicalcenterproject.domain.web;

import com.example.medicalcenterproject.domain.dtos.UserLoginDTO;
import com.example.medicalcenterproject.domain.dtos.UserRegisterDTO;
import com.example.medicalcenterproject.domain.entities.User;
import com.example.medicalcenterproject.domain.services.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class AuthController extends BaseController{

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }


    @GetMapping("/register")
    public String getRegister(Model model) {
        if (!model.containsAttribute("userRegister")) {
            model.addAttribute("userRegister", new UserRegisterDTO());
        }
        return "register";
    }

    @PostMapping("/register")
    public String postRegister(@Valid @ModelAttribute("userRegister") UserRegisterDTO dto,
                               BindingResult br,
                               RedirectAttributes ra) {

        if (br.hasErrors()) {
            ra.addFlashAttribute("org.springframework.validation.BindingResult.userRegister", br);
            ra.addFlashAttribute("userRegister", dto);
            return "redirect:/auth/register";
        }

        try {
            userService.register(dto);
            return "redirect:/auth/login";
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("userRegister", dto);
            return "redirect:/auth/register";
        }
    }

    @GetMapping("/login")
    public String getLogin(Model model) {
        if (!model.containsAttribute("userLogin")) {
            model.addAttribute("userLogin", new UserLoginDTO());
        }
        return "login";
    }

    @PostMapping("/login")
    public String postLogin(@Valid @ModelAttribute("userLogin") UserLoginDTO dto,
                            BindingResult br,
                            RedirectAttributes ra,
                            HttpSession session) {

        if (br.hasErrors()) {
            ra.addFlashAttribute("org.springframework.validation.BindingResult.userLogin", br);
            ra.addFlashAttribute("userLogin", dto);
            return "redirect:/auth/login";
        }

        try {
            User user = userService.authenticate(dto);
            session.setAttribute("uid", user.getId());
            session.setAttribute("uname", user.getUsername());
            session.setAttribute("roles", user.getRoles());
            return "redirect:/users/profile";
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("error", "Invalid username or password.");
            ra.addFlashAttribute("userLogin", dto);
            return "redirect:/auth/login";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

}
