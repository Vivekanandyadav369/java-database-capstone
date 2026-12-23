package com.project.back_end.services;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class TokenService {

  public static final String ROLE_ADMIN = "admin";
  public static final String ROLE_DOCTOR = "doctor";
  public static final String ROLE_PATIENT = "patient";

  @Value("${jwt.secret}")
  private String jwtSecret;

  private SecretKey getSigningKey() {
    return Keys.hmacShaKeyFor(
        jwtSecret.getBytes(StandardCharsets.UTF_8));
  }

  // Generate a JWT containing the user's identity and role
  public String generateToken(String subject, String role) {

    if (subject == null || subject.isBlank()
        || role == null || role.isBlank()) {
      throw new IllegalArgumentException(
          "Token subject and role are required");
    }

    Date now = new Date();
    Date expiry = new Date(now.getTime() + 7 * 24 * 60 * 60 * 1000L);

    return Jwts.builder()
        .subject(subject)
        .claim("role", role)
        .issuedAt(now)
        .expiration(expiry)
        .signWith(getSigningKey())
        .compact();
  }

  // Parse and verify the JWT
  private Claims extractClaims(String token) {
    return Jwts.parser()
        .verifyWith(getSigningKey())
        .build()
        .parseSignedClaims(token)
        .getPayload();
  }

  // Extract username or email from JWT subject
  public String extractSubject(String token) {
    return extractClaims(token).getSubject();
  }

  // Extract user role from JWT
  public String extractRole(String token) {
    return extractClaims(token).get("role", String.class);
  }

  // Validate token signature, expiration and role
  public boolean isTokenValid(String token, String expectedRole) {
    try {
      return expectedRole != null
          && expectedRole.equals(extractRole(token));
    } catch (JwtException | IllegalArgumentException e) {
      return false;
    }
  }

  // Validate token signature, expiration, subject and role
  public boolean isTokenValid(
      String token, String subject, String expectedRole) {

    try {
      Claims claims = extractClaims(token);

      return subject != null
          && subject.equals(claims.getSubject())
          && expectedRole != null
          && expectedRole.equals(claims.get("role", String.class));

    } catch (JwtException | IllegalArgumentException e) {
      return false;
    }
  }
}