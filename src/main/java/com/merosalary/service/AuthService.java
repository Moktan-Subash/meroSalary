package com.merosalary.service;

import com.merosalary.dto.AuthResponse;
import com.merosalary.dto.LoginRequest;
import com.merosalary.dto.RegisterRequest;
import com.merosalary.model.User;
import com.merosalary.repository.UserRepository;
import com.merosalary.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse register (RegisterRequest request){
        //check duplicate
        if (userRepository.findByEmail(request.getEmail()).isPresent()){
            throw new RuntimeException("Email already exists");
        }

        //build user
        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .role(request.getRole())
                .isActive(true)
                .build();

        //save user
        User savedUser = userRepository.save(user);

        //token
        String token = jwtService.generateToken(savedUser);

        //build response
        return AuthResponse.builder()
                .token(token)
                .email(savedUser.getEmail())
                .role(savedUser.getRole())
                .fullName(savedUser.getFullName()).build();
    }


    public AuthResponse login(LoginRequest request) {
        // 1. find user
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        // 2. verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        // 3. generate token
        String token = jwtService.generateToken(user);

        // 4. return response
        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .build();
    }
}


//this is the brain of authentication for userlogin and registergit