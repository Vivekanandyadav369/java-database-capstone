package com.project.back_end.controllers;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.project.back_end.DTO.Login;
import com.project.back_end.models.Patient;
import com.project.back_end.services.PatientService;
import com.project.back_end.services.AppointmentService;

@RestController
@RequestMapping("/patient")
public class PatientController {

  private final PatientService patientService;
  private final AppointmentService appointmentService;

  public PatientController(
      PatientService patientService,
      AppointmentService appointmentService) {
    this.patientService = patientService;
    this.appointmentService = appointmentService;
  }

  @PostMapping
  public ResponseEntity<Map<String, String>> createPatient(
      @Valid @RequestBody Patient patient) {

    if (patientService.patientExists(patient.getEmail(), patient.getPhone())) {
      return ResponseEntity.status(HttpStatus.CONFLICT)
          .body(Map.of("message", "Patient already exists"));
    }

    int result = patientService.createPatient(patient);

    if (result == 1) {
      return ResponseEntity.status(HttpStatus.CREATED)
          .body(Map.of("message", "Patient registered successfully"));
    }

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(Map.of("message", "Unable to register patient"));
  }

  @PostMapping("/login")
  public ResponseEntity<Map<String, String>> login(@Valid @RequestBody Login login) {

    String token = patientService.loginPatient(
        login.getEmail(), login.getPassword());

    if (token == null) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(Map.of("message", "Invalid email or password"));
    }

    return ResponseEntity.ok(Map.of(
        "message", "Login successful",
        "token", token));
  }

  @GetMapping("/{token}")
  public ResponseEntity<Map<String, Object>> getPatient(
      @PathVariable String token) {

    Patient patient = patientService.getPatientDetails(token);

    if (patient == null) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(Map.of("message", "Invalid or expired token"));
    }

    return ResponseEntity.ok(Map.of("patient", patient));
  }

  @GetMapping("/{id}/{user}/{token}")
  public ResponseEntity<Map<String, Object>> getPatientAppointments(
      @PathVariable Long id,
      @PathVariable String user,
      @PathVariable String token) {

    var appointments = appointmentService.getPatientAppointments(
        id, user, token);

    if (appointments == null) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(Map.of("message", "Invalid token or access denied"));
    }

    return ResponseEntity.ok(Map.of("appointments", appointments));
  }

  @GetMapping("/filter/{condition}/{name}/{token}")
  public ResponseEntity<Map<String, Object>> filterPatientAppointments(
      @PathVariable String condition,
      @PathVariable String name,
      @PathVariable String token) {

    var appointments = appointmentService.filterPatientAppointments(
        condition, name, token);

    if (appointments == null) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(Map.of("message", "Invalid or expired token"));
    }

    return ResponseEntity.ok(Map.of("appointments", appointments));
  }
}