package com.trumio.project.expense_tracker_app.Controller;

import com.trumio.project.expense_tracker_app.Entity.User;
import com.trumio.project.expense_tracker_app.Repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    // ✅ Constructor Injection
    public AuthController(UserRepository userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public String register(@RequestBody User user) {

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepo.save(user);

        return "User Registered";
    }

    @PostMapping("/login")
    public String login(@RequestBody User user) {
        return "JWT_TOKEN_LATER";
    }
}
