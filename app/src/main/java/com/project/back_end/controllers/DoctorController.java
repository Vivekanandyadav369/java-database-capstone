package com.project.back_end.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.project.back_end.DTO.Login;
import com.project.back_end.models.Doctor;
import com.project.back_end.services.DoctorService;

@RestController
@RequestMapping("/doctor")
public class DoctorController {

  private final DoctorService doctorService;

  public DoctorController(DoctorService doctorService) {
    this.doctorService = doctorService;
  }

  @GetMapping
  public ResponseEntity<Map<String, List<Doctor>>> getDoctor() {
    return ResponseEntity.ok(Map.of("doctors", doctorService.getDoctors()));
  }

  @PostMapping("/login")
  public ResponseEntity<Map<String, String>> doctorLogin(
      @RequestBody Login login) {

    String token = doctorService.doctorLogin(
        login.getEmail(), login.getPassword());

    if (token == null) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(Map.of("message", "Invalid email or password"));
    }

    return ResponseEntity.ok(Map.of(
        "message", "Login successful",
        "token", token));
  }

  @PostMapping("/{token}")
  public ResponseEntity<Map<String, String>> saveDoctor(
      @Valid @RequestBody Doctor doctor,
      @PathVariable String token) {

    int result = doctorService.saveDoctor(doctor, token);

    if (result == 1) {
      return ResponseEntity.status(HttpStatus.CREATED)
          .body(Map.of("message", "Doctor added successfully"));
    }

    if (result == -1) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(Map.of("message", "Admin login required"));
    }

    if (result == -2) {
      return ResponseEntity.status(HttpStatus.CONFLICT)
          .body(Map.of("message", "Doctor email already exists"));
    }

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(Map.of("message", "Unable to add doctor"));
  }

  @DeleteMapping("/{id}/{token}")
  public ResponseEntity<Map<String, String>> deleteDoctor(
      @PathVariable Long id,
      @PathVariable String token) {

    int result = doctorService.deleteDoctor(id, token);

    if (result == 1) {
      return ResponseEntity.ok(
          Map.of("message", "Doctor deleted successfully"));
    }

    if (result == -1) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(Map.of("message", "Admin login required"));
    }

    if (result == -2) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body(Map.of("message", "Doctor not found"));
    }

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(Map.of("message", "Unable to delete doctor"));
  }

  @GetMapping("/filter/{name}/{time}/{specialty}")
  public ResponseEntity<Map<String, List<Doctor>>> filterDoctors(
      @PathVariable String name,
      @PathVariable String time,
      @PathVariable String specialty) {

    List<Doctor> doctors = doctorService.filterDoctors(name, time, specialty);

    return ResponseEntity.ok(Map.of("doctors", doctors));
  }
}