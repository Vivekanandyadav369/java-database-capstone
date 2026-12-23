package com.project.back_end.mvc;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.project.back_end.services.AdminService;
import com.project.back_end.services.TokenService;
import com.project.back_end.repo.DoctorRepository;

@Controller
public class DashboardController {

  private final AdminService adminService;
  private final TokenService tokenService;
  private final DoctorRepository doctorRepository;

  public DashboardController(
      AdminService adminService,
      TokenService tokenService,
      DoctorRepository doctorRepository) {

    this.adminService = adminService;
    this.tokenService = tokenService;
    this.doctorRepository = doctorRepository;
  }

  @GetMapping("/adminDashboard/{token}")
  public String adminDashboard(@PathVariable String token) {

    if (adminService.isAdminTokenValid(token)) {
      return "admin/adminDashboard";
    }

    return "redirect:/";
  }

  @GetMapping("/doctorDashboard/{token}")
  public String doctorDashboard(@PathVariable String token) {

    if (!tokenService.isTokenValid(token, TokenService.ROLE_DOCTOR)) {
      return "redirect:/";
    }

    try {
      String email = tokenService.extractSubject(token);

      if (doctorRepository.findByEmail(email) != null) {
        return "doctor/doctorDashboard";
      }

    } catch (Exception e) {
      System.out.println("Invalid doctor token: " + e.getMessage());
    }

    return "redirect:/";
  }
}