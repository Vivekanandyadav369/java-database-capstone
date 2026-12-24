package com.project.back_end.controllers;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.project.back_end.DTO.AdminLogin;
import com.project.back_end.services.AdminService;

@RestController
@RequestMapping("/admin")
public class AdminController {

  private final AdminService adminService;

  public AdminController(AdminService adminService) {
    this.adminService = adminService;
  }

  @PostMapping
  public ResponseEntity<Map<String, String>> adminLogin(
      @Valid @RequestBody AdminLogin admin) {

    String token = adminService.loginAdmin(
        admin.getUsername(), admin.getPassword());

    if (token == null) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(Map.of("message", "Invalid admin credentials"));
    }

    return ResponseEntity.ok(Map.of(
        "message", "Login successful",
        "token", token));
  }
}