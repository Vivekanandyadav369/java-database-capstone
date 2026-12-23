package com.project.back_end.services;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.project.back_end.models.Admin;
import com.project.back_end.repo.AdminRepository;

@Service
public class AdminService {

  private final AdminRepository adminRepository;
  private final TokenService tokenService;
  private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

  public AdminService(AdminRepository adminRepository, TokenService tokenService) {
    this.adminRepository = adminRepository;
    this.tokenService = tokenService;
  }

  public String loginAdmin(String username, String password) {
    Admin admin = adminRepository.findByUsername(username);

    if (admin == null) {
      return null;
    }

    String savedPassword = admin.getPassword();
    boolean validPassword;

    if (savedPassword.startsWith("$2a$")
        || savedPassword.startsWith("$2b$")
        || savedPassword.startsWith("$2y$")) {
      validPassword = passwordEncoder.matches(password, savedPassword);
    } else {
      validPassword = savedPassword.equals(password);

      if (validPassword) {
        admin.setPassword(passwordEncoder.encode(password));
        adminRepository.save(admin);
      }
    }

    if (!validPassword) {
      return null;
    }

    return tokenService.generateToken(
        admin.getUsername(),
        TokenService.ROLE_ADMIN);
  }

  public boolean isAdminTokenValid(String token) {
    try {
      if (!tokenService.isTokenValid(token, TokenService.ROLE_ADMIN)) {
        return false;
      }

      String username = tokenService.extractSubject(token);

      return adminRepository.findByUsername(username) != null;

    } catch (Exception e) {
      return false;
    }
  }
}