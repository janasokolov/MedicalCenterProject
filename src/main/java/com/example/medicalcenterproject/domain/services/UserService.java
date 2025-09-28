package com.example.medicalcenterproject.domain.services;

import com.example.medicalcenterproject.domain.dtos.UserLoginDTO;
import com.example.medicalcenterproject.domain.dtos.UserRegisterDTO;
import com.example.medicalcenterproject.domain.entities.User;
import com.example.medicalcenterproject.domain.enums.Role;
import com.example.medicalcenterproject.domain.repositories.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

//@Service
//public class UserService {
//
//    private final UserRepository userRepository;
//
//    public UserService(UserRepository userRepository) {
//        this.userRepository = userRepository;
//    }
//
//
//    @Transactional
//    public void register(UserRegisterDTO dto) {
//        // osnovne validacije
//        if (userRepository.existsByUsername(dto.getUsername())) {
//            throw new IllegalStateException("Username is already taken.");
//        }
//        if (userRepository.existsByEmail(dto.getEmail())) {
//            throw new IllegalStateException("Email is already in use.");
//        }
//        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
//            throw new IllegalArgumentException("Passwords do not match.");
//        }
//
//        // mapiranje DTO -> entitet (ručno ili ModelMapper)
//        User user = new User()
//                .setUsername(dto.getUsername())
//                .setPassword(dto.getPassword())
//                .setEmail(dto.getEmail())
//                .setFirstName(dto.getFirstName())
//                .setLastName(dto.getLastName())
//                .setBirthday(dto.getBirthday());
//
//        // podrazumevana rola
//        Set<Role> roles = new HashSet<>();
//        roles.add(Role.PATIENT);
//
//        // opciono: prvi korisnik postaje i ADMIN
//        if (userRepository.count() == 0) {
//            roles.add(Role.ADMIN);
//        }
//
//        user.setRoles(roles);
//
//        userRepository.save(user);
//    }
//
//
//    public User authenticate(UserLoginDTO dto) {
//        User user = (User) userRepository.findByUsername(dto.getUsername())
//                .orElseThrow(() -> new IllegalArgumentException("Bad credential."));
//
//        if (!dto.getPassword().equals(user.getPassword())) {
//            throw new IllegalArgumentException("Bad credentials.");
//        }
//        return user;
//    }
//
//    public User getById(Long id) {
//        return userRepository.findById(id)
//                .orElseThrow(() -> new IllegalArgumentException("Korisnik ne postoji."));
//    }
//}

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void register(UserRegisterDTO dto) {
        String username = dto.getUsername().trim();
        String email = dto.getEmail().trim().toLowerCase();

        if (userRepository.existsByUsername(username)) {
            throw new IllegalStateException("Username is already taken.");
        }
        if (userRepository.existsByEmail(email)) {
            throw new IllegalStateException("Email is already in use.");
        }
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        User user = new User()
                .setUsername(username)
                .setPassword(passwordEncoder.encode(dto.getPassword()))
                .setEmail(email)
                .setFirstName(dto.getFirstName())
                .setLastName(dto.getLastName())
                .setBirthday(dto.getBirthday());

        Set<Role> roles = new HashSet<>();
        roles.add(Role.PATIENT);
        if (userRepository.count() == 0) {
            roles.add(Role.ADMIN);
        }
        user.setRoles(roles);

        userRepository.save(user);
    }

    public User authenticate(UserLoginDTO dto) {
        User user = userRepository.findByUsername(dto.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Bad credentials."));
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Bad credentials.");
        }
        return user;
    }

    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
    }
}


