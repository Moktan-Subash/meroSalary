package com.merosalary.security;

import com.merosalary.model.User;
import com.merosalary.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");
        if (authHeader == null ||!authHeader.startsWith("Bearer ")){
            filterChain.doFilter(request,response);
            return;
        }

        final String token = authHeader.substring(7);
        final String email = jwtService.extractEmail(token);
        if (email != null && SecurityContextHolder.getContext().getAuthentication()==null){
            //lok up user and validate
            User user = userRepository.findByEmail(email).orElse(null);

            if(user !=null && jwtService.isTokenValid(user, token)){
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        user,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_"+user.getRole().name()))
                );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);

            }

        }
        filterChain.doFilter(request, response);
    }
}




/*
*  ---
  🏠 Your code

  - User, UserRepository — your own classes

  ---
  🌐 Servlet (HTTP plumbing)

  - HttpServletRequest — the incoming request object
  - HttpServletResponse — the outgoing response object
  - FilterChain — the conveyor belt of filters requests pass through
  - ServletException, IOException — errors that can happen

  Why? Filters deal with raw HTTP, so they need Java's HTTP classes.

  ---
  🧸 Lombok

  - @RequiredArgsConstructor — auto-makes constructor for final fields

  ---
  🔐 Spring Security stuff

  - OncePerRequestFilter — the parent class you extend
  - UsernamePasswordAuthenticationToken — "this user is authenticated" object
  - SimpleGrantedAuthority — represents a permission/role
  - SecurityContextHolder — Spring's "who's logged in right now" storage
  - WebAuthenticationDetailsSource — attaches IP, session info to auth

  Why? Filter's job = tell Spring Security "this user is real". These are the tools.

  ---
  ⚙️  Spring core

  - @Component — makes this class a Spring bean

  ---
  📦 Java standard

  - List — for the list of roles

  ---
  🎯 The big picture

  Your filter is doing 3 things, and each group of imports maps to one:

  ┌─────────────────────────────────────┬───────────────────────────────────┐
  │               Purpose               │           Imports group           │
  ├─────────────────────────────────────┼───────────────────────────────────┤
  │ Read HTTP request                   │ Servlet                           │
  ├─────────────────────────────────────┼───────────────────────────────────┤
  │ Check token, load user              │ Your code + JJWT (via JwtService) │
  ├─────────────────────────────────────┼───────────────────────────────────┤
  │ Tell Spring "user is authenticated" │ Spring Security                   │
  └─────────────────────────────────────┴───────────────────────────────────┘



    -----------------------------------------
    * why are the core concept in JwtAuthfilter:
    *
⏺ 5 core concepts

  ---
  1. Stateless Authentication

  Server doesn't remember who's logged in. The token itself carries the proof. No sessions, no DB lookup to check "is this user logged in".

  ---
  2. Bearer Token Pattern

  Standard HTTP header format:
  Authorization: Bearer <token>
  "Bearer" just means: "whoever carries this token is the authenticated user".

  ---
  3. Filter Chain

  Every HTTP request passes through a chain of filters BEFORE reaching your controller. Each filter can inspect, modify, or block the request. Yours = JWT
  filter.

  Request → Filter 1 → Filter 2 → JwtFilter → Controller

  ---
  4. SecurityContext

  Spring Security's storage for "who's logged in right now". Per-request, per-thread. Your filter's job = fill this up. Controllers read from it to know the
  user.

  SecurityContextHolder.getContext().getAuthentication();

  ---
  5. Authorization Object

  When you say "this user is authenticated", you create a UsernamePasswordAuthenticationToken holding:
  - The user (principal)
  - Their roles (authorities)

  Spring Security uses this for @PreAuthorize checks, hasRole(), etc.

  ---
  Bonus concept — JWT structure:
  - Header (algorithm)
  - Payload (email, role, expiry) → NOT encrypted, just encoded
  - Signature (proof not tampered)

  Important: JWT is NOT secret. Anyone can read the payload. Signature just proves it's authentic. Never put passwords/sensitive data in it.

  ---
  Master these 5 → JWT is done forever. 🎯

❯ explain the work process

⏺ The full JWT auth flow — follow the arrows:

  ---
  🎬 Part 1: Register (one time)

  User fills form → POST /api/auth/register { email, password }
      ↓
  AuthController → AuthService
      ↓
  AuthService:
    - hash password with BCrypt
    - save User to DB via UserRepository
    - generate JWT via JwtService
      ↓
  Return { token, email, role } to user

  ---
  🎬 Part 2: Login (whenever user comes back)

  User fills form → POST /api/auth/login { email, password }
      ↓
  AuthController → AuthService
      ↓
  AuthService:
    - find user by email
    - compare typed password vs hashed password
    - if match → generate JWT
      ↓
  Return { token } to user

  User stores token in browser (localStorage or cookie).

  ---
  🎬 Part 3: Authenticated requests (every future call)

  User → GET /api/profile
        Headers: Authorization: Bearer eyJhbGci...
      ↓
  🛂 JwtAuthFilter runs FIRST:
    - read header
    - extract token
    - extract email from token
    - load user from DB
    - validate token (signature + expiry)
    - if valid → put User in SecurityContext
      ↓
  ➡️   filterChain.doFilter() → continues to controller
      ↓
  ProfileController:
    - SecurityContextHolder.getContext().getAuthentication() → gets User
    - returns user's profile
      ↓
  Response → User

  ---
  🎬 Part 4: Invalid / missing token

  User → GET /api/profile (no token OR expired token)
      ↓
  JwtAuthFilter:
    - no valid auth set in SecurityContext
      ↓
  Continues to controller
      ↓
  SecurityConfig says this route needs auth
      ↓
  Spring Security → 401 Unauthorized

  ---
  🧠 Key insight

  Login happens ONCE. After that, every request is just:

  ▎ "Here's my token" → filter checks it → controller serves you.

  No DB lookup to check "logged in or not". No session. Just the token every time.

  That's why it scales. 1000 servers, any of them can handle any request — they all can verify the same token using the same secret.
    *



                                                                                         */