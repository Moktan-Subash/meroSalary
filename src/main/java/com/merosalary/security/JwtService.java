package com.merosalary.security;

import com.merosalary.model.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import io.jsonwebtoken.Claims;
@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;
    @Value("${jwt.expiration}")
    private Long expiration;


    //public method
    //objective: we are generating JWT string from the User which is the combination of user email, role,issue date,expiration and stamp with my security key
    /*
    * ❯ what is JWT string?

⏺ A JWT is a long text string with 3 parts separated by dots:

  eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJzdWJhc2hAeC5jb20iLCJyb2xlIjoiRU1QTE9ZRUUiLCJleHAiOjE3MTAwMH0.Xfl0jMabc123

  3 parts:
  1. Header → algorithm used (HS256)
  2. Payload → actual data (email, role, expiry)
  3. Signature → proof it's real (signed with your secret)

  What it does:
  - Server gives it to user on login
  - User sends it back with every request
  - Server verifies it to know who the user is

  Like a digital wristband at a concert 🎟️  — you show it at every door to prove you paid.
  *
  *
  * --------------------------------------------
  * ⏺ JwtService does 3 things:

  1. Generate — creates a signed JWT from a User (email + role + expiry, stamped with secret)

  2. Extract — reads info back out:
  - extractEmail() → who is this token for?
  - extractAllClaims() → give me all data inside
  - extractExpiration() → when does it die?

  3. Validate — 2 boolean checks:
  - isTokenExpired() → is it dead?
  - isTokenValid() → does email match user AND not expired?
  * ---------------------------------------------
  *
  *
  *
  *
  *
  *   */
    public String generateToken(User user){
        //todo
        long now=System.currentTimeMillis();
        return Jwts.builder()
                .subject(user.getEmail())
                .claim("role", user.getRole())
                .issuedAt(new Date( now))
                .expiration(new Date(now + expiration))
                .signWith(getSignInKey())
                .compact();
    }
    public String extractEmail(String token){
        return extractAllClaims(token).getSubject();
    }

    public boolean isTokenValid(User user, String token){
        String email = extractEmail(token);
        return email.equals(user.getEmail())&& !isTokenExpired(token);
    }


    //private helpers

    private boolean isTokenExpired(String token){
        return extractExpiration(token).before(new Date());
    }
    private Date extractExpiration(String token){
        return extractAllClaims(token).getExpiration();
    }

    /*
    *  objective: parses a JWT string back into data using your secret.
     * */
    private Claims extractAllClaims(String token){
        return Jwts.parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
    private SecretKey getSignInKey(){
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
        }






}
