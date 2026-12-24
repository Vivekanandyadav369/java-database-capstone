package com.project.back_end.controllers;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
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

  // Get all doctors
  @GetMapping
  public ResponseEntity<Map<String, List<Doctor>>> getDoctor() {

    return ResponseEntity.ok(
        Map.of("doctors", doctorService.getDoctors()));
  }

  // Doctor login
  @PostMapping("/login")
  public ResponseEntity<Map<String, String>> doctorLogin(
      @Valid @RequestBody Login login) {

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

  // Add doctor (Admin only)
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

  // Update doctor (Admin only)
  @PutMapping("/{token}")
  public ResponseEntity<Map<String, String>> updateDoctor(
      @RequestBody Doctor doctor,
      @PathVariable String token) {

    int result = doctorService.updateDoctor(doctor, token);

    switch (result) {

      case 1:
        return ResponseEntity.ok(
            Map.of("message", "Doctor updated successfully"));

      case -1:
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(Map.of("message", "Admin login required"));

      case -2:
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(Map.of("message", "Doctor not found"));

      case -3:
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(Map.of("message", "Doctor email already exists"));

      default:
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Map.of("message", "Unable to update doctor"));
    }
  }

  // Delete doctor (Admin only)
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

  // Get doctor availability for a specific date
  @GetMapping("/availability/{doctorId}/{date}")
  public ResponseEntity<Map<String, Object>> getDoctorAvailability(
      @PathVariable Long doctorId,
      @PathVariable String date) {

    try {

      LocalDate appointmentDate = LocalDate.parse(date);

      List<String> availableTimes = doctorService.getDoctorAvailability(
          doctorId, appointmentDate);

      return ResponseEntity.ok(Map.of(
          "doctorId", doctorId,
          "date", appointmentDate.toString(),
          "availableTimes", availableTimes));

    } catch (DateTimeParseException e) {

      return ResponseEntity.badRequest()
          .body(Map.of("message", "Invalid date format. Use yyyy-MM-dd"));
    }
  }

  // Filter doctors
  @GetMapping("/filter/{name}/{time}/{specialty}")
  public ResponseEntity<Map<String, List<Doctor>>> filterDoctors(
      @PathVariable String name,
      @PathVariable String time,
      @PathVariable String specialty) {

    List<Doctor> doctors = doctorService.filterDoctors(
        name, time, specialty);

    return ResponseEntity.ok(Map.of("doctors", doctors));
  }
}