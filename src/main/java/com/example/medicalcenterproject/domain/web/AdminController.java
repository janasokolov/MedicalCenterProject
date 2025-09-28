//package com.example.medicalcenterproject.domain.web;
//
//import com.example.medicalcenterproject.domain.repositories.AppointmentRepository;
//import com.example.medicalcenterproject.domain.repositories.UserRepository;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//
//@Authorizes("hasRole('ADMIN')")
//@Controller
//@RequestMapping("/admin")
//public class AdminController {
//
//    private final UserRepository userRepo;
//    private final AppointmentRepository apptRepo;
//
//    public AdminController(UserRepository u, AppointmentRepository a) {
//        this.userRepo = u; this.apptRepo = a;
//    }
//
//    @GetMapping
//    public String dashboard(Model model) {
//        model.addAttribute("usersCount", userRepo.count());
//        model.addAttribute("appointmentsToday", apptRepo.countByDate(java.time.LocalDate.now()));
//        return "admin/dashboard";
//    }
//}

