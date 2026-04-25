package com.merosalary.controller;

import com.merosalary.dto.AuthResponse;
import com.merosalary.dto.LoginRequest;
import com.merosalary.dto.RegisterRequest;
import com.merosalary.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor

public class AuthController {

    private final AuthService authService;

    //register
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request){
        return ResponseEntity.ok(authService.register(request));
    }

    //login
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login (@RequestBody LoginRequest request){
        return ResponseEntity.ok(authService.login(request));

    }
}


/*
*   - @PostMapping → handles POST requests
  - @RequestBody → "convert the JSON body into this DTO"
  - ResponseEntity.ok(...) → wraps response with HTTP 200 status
  *
  * */