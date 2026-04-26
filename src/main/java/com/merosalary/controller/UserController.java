package com.merosalary.controller;


import com.merosalary.dto.UserResponse;
import com.merosalary.model.User;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor

public class UserController {

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(@AuthenticationPrincipal User user){
        UserResponse userResponse = UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .address(user.getAddress())
                .photoUrl(user.getPhotoUrl())
                .isActive(user.isActive())
                .role(user.getRole())
                .build();
        return ResponseEntity.ok(userResponse);
    }

}



/*⏺ What we did

  Built /api/me — a protected endpoint that returns the logged-in user's profile.

  3 pieces:
  1. UserResponse DTO — clean shape (no password)
  2. UserController — single GET /api/me endpoint
  3. @AuthenticationPrincipal User user — magic param that pulls the current user out of SecurityContext

  ---
  Why it matters

  This was the proof that JWT auth actually works end-to-end. Before today:
  - ✅ You could register
  - ✅ You could login + get token
  - ❌ But no protected route to test the token on

  Now you've proven the full chain:

  Login → get token → send token in header → JwtAuthFilter verifies →
  SecurityContext set → /api/me reads current user → returns profile

  If any link in this chain was broken, /api/me wouldn't return your data. It works = your auth foundation is solid.

  ---
  Bonus learning

  - @AuthenticationPrincipal saves you from SecurityContextHolder.getContext().getAuthentication().getPrincipal() — Spring injects the user directly. Cleaner.
  - Your other features (employer dashboard, withdrawals, transactions) all use this same pattern — every protected endpoint just adds @AuthenticationPrincipal
  User user and they get the logged-in user automatically.

  That's the foundation. 🏗️      */