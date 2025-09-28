//package com.example.medicalcenterproject.domain.services;
//
//import com.example.medicalcenterproject.domain.entities.PasswordResetToken;
//import com.example.medicalcenterproject.domain.entities.User;
//import com.example.medicalcenterproject.domain.repositories.PasswordResetTokenRepository;
//import com.example.medicalcenterproject.domain.repositories.UserRepository;
//import jakarta.transaction.Transactional;
//import org.springframework.stereotype.Service;
//
//import java.time.LocalDateTime;
//import java.util.Optional;
//import java.util.UUID;
//
//@Service
//public class PasswordResetService {
//    private final UserRepository userRepo;
//    private final PasswordResetTokenRepository tokenRepo;
////    private final PasswordEncoder encoder;
//    private final MailService mail;
//
//    public PasswordResetService(UserRepository userRepo, PasswordResetTokenRepository tokenRepo, MailService mail) {
//        this.userRepo = userRepo;
//        this.tokenRepo = tokenRepo;
//        this.mail = mail;
//    }
//
////    public void requestReset(String email) {
////        Optional<User> opt = userRepo.findByEmail(email.trim().toLowerCase());
////        if (opt.isPresent()) {
////            User u = opt.get();
////            String token = UUID.randomUUID().toString();
////            PasswordResetToken prt = new PasswordResetToken();
////            prt.setToken(token);
////            prt.setUser(u);
////            prt.setExpiresAt(LocalDateTime.now().plusMinutes(30));
////            tokenRepo.save(prt);
////            mail.sendResetLink(u.getEmail(), token);
////        }
////    }
//
//    @Transactional
//    public void requestReset(String email) {
//        if (email == null) return;
//        String normalized = email.trim().toLowerCase();
//
//        userRepo.findByEmail(normalized).ifPresent(u -> {
//            String token = UUID.randomUUID().toString();
//
//            PasswordResetToken prt = tokenRepo.findByUserId(u.getId())
//                    .orElseGet(() -> new PasswordResetToken().setUser(u));
//
//            prt.setToken(token);
//            prt.setExpiresAt(LocalDateTime.now().plusMinutes(30));
//            prt.setUsed(false);
//
//            tokenRepo.save(prt);
//            mail.sendResetLink(u.getEmail(), token);
//        });
//    }
////
////    public void reset(String token, String newPassword) {
////        PasswordResetToken prt = tokenRepo.findByToken(token)
////                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired link"));
////
////        if (prt.isUsed() || prt.getExpiresAt().isBefore(LocalDateTime.now())) {
////            throw new IllegalArgumentException("Invalid or expired link");
////        }
////
////        User u = prt.getUser();
//////        u.setPassword(encoder.encode(newPassword));
////        userRepo.save(u);
////
////        prt.setUsed(true);
////        tokenRepo.save(prt); // ili tokenRepo.delete(prt);
////    }
//
//    @Transactional
//    public void reset(String token, String newPassword) {
//        PasswordResetToken prt = tokenRepo.findByToken(token)
//                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired link"));
//
//        if (prt.isUsed() || prt.getExpiresAt().isBefore(LocalDateTime.now())) {
//            throw new IllegalArgumentException("Invalid or expired link");
//        }
//
//        User u = prt.getUser();
//        u.setPassword(newPassword);
//        userRepo.save(u);
//
//        prt.setUsed(true);
//        tokenRepo.save(prt);
//    }
//}

package com.example.medicalcenterproject.domain.services;

import com.example.medicalcenterproject.domain.entities.PasswordResetToken;
import com.example.medicalcenterproject.domain.entities.User;
import com.example.medicalcenterproject.domain.repositories.PasswordResetTokenRepository;
import com.example.medicalcenterproject.domain.repositories.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PasswordResetService {
    private final UserRepository userRepo;
    private final PasswordResetTokenRepository tokenRepo;
    private final MailService mail;
    private final PasswordEncoder encoder;

    public PasswordResetService(UserRepository userRepo,
                                PasswordResetTokenRepository tokenRepo,
                                MailService mail,
                                PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.tokenRepo = tokenRepo;
        this.mail = mail;
        this.encoder = encoder;
    }

    @Transactional
    public void requestReset(String email) {
        if (email == null) return;
        String normalized = email.trim().toLowerCase();

        userRepo.findByEmail(normalized).ifPresent(u -> {
            String token = UUID.randomUUID().toString();

            PasswordResetToken prt = tokenRepo.findByUserId(u.getId())
                    .orElseGet(() -> new PasswordResetToken().setUser(u));

            prt.setToken(token);
            prt.setExpiresAt(LocalDateTime.now().plusMinutes(30));
            prt.setUsed(false);

            tokenRepo.save(prt);

            mail.sendResetLink(u.getEmail(), token);
        });
    }

    @Transactional
    public void reset(String token, String newPassword) {
        PasswordResetToken prt = tokenRepo.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired link"));

        if (prt.isUsed() || prt.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Invalid or expired link");
        }

        User u = prt.getUser();

        u.setPassword(encoder.encode(newPassword));
        userRepo.save(u);

        prt.setUsed(true);
        tokenRepo.save(prt);
    }
}
