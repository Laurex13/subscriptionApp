package com.subscription.subscriptionapi.controller;

import com.subscription.subscriptionapi.entity.Customer;
import com.subscription.subscriptionapi.enums.Role;
import com.subscription.subscriptionapi.repository.CustomerRepository;
import com.subscription.subscriptionapi.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @PostMapping("/register")
    public Map<String, String> register(@RequestBody Customer customer) {

        customer.setRole(Role.CUSTOMER);

        customer.setPassword(passwordEncoder.encode(customer.getPassword()));

        customerRepository.save(customer);

        String token = jwtUtil.generateToken(customer.getEmail());

        return Map.of("token", token);
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Customer request) {

        Customer customer = customerRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!customer.getPassword().equals(request.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }
        if (!passwordEncoder.matches(request.getPassword(), customer.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(customer.getEmail());

        return Map.of("token", token);
    }
}