package com.project.back_end.controllers;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.project.back_end.models.Appointment;
import com.project.back_end.services.AppointmentService;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

  private final AppointmentService appointmentService;

  public AppointmentController(AppointmentService appointmentService) {
    this.appointmentService = appointmentService;
  }

  @PostMapping("/{token}")
  public ResponseEntity<Map<String, String>> bookAppointment(
      @Valid @RequestBody Appointment appointment,
      @PathVariable String token) {

    int result = appointmentService.bookAppointment(appointment, token);

    switch (result) {
      case 1:
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(Map.of("message", "Appointment booked successfully"));
      case -1:
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(Map.of("message", "Invalid or expired token"));
      case -2:
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(Map.of("message", "Patient not found"));
      case -3:
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(Map.of("message", "Doctor not found"));
      case -4:
        return ResponseEntity.badRequest()
            .body(Map.of("message", "Invalid date or unavailable time slot"));
      case -5:
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(Map.of("message", "This appointment slot is already booked"));
      default:
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Map.of("message", "Unable to book appointment"));
    }
  }

  @GetMapping("/{date}/{patientName}/{token}")
  public ResponseEntity<Map<String, Object>> getAppointments(
      @PathVariable String date,
      @PathVariable String patientName,
      @PathVariable String token) {

    try {
      LocalDate appointmentDate = LocalDate.parse(date);

      var appointments = appointmentService.getDoctorAppointments(
          appointmentDate, patientName, token);

      if (appointments == null) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(Map.of("message", "Invalid doctor token"));
      }

      return ResponseEntity.ok(Map.of("appointments", appointments));

    } catch (DateTimeParseException e) {
      return ResponseEntity.badRequest()
          .body(Map.of("message", "Invalid appointment date"));
    }
  }

  @PutMapping("/{token}")
  public ResponseEntity<Map<String, String>> updateAppointment(
      @Valid @RequestBody Appointment appointment,
      @PathVariable String token) {

    int result = appointmentService.updateAppointment(appointment, token);

    switch (result) {
      case 1:
        return ResponseEntity.ok(
            Map.of("message", "Appointment updated successfully"));
      case -1:
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(Map.of("message", "Invalid patient token"));
      case -2:
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(Map.of("message", "Appointment not found"));
      case -3:
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(Map.of("message", "Doctor not found"));
      case -4:
        return ResponseEntity.badRequest()
            .body(Map.of("message", "Invalid date or unavailable time slot"));
      case -5:
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(Map.of("message", "This appointment slot is already booked"));
      default:
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Map.of("message", "Unable to update appointment"));
    }
  }

  @DeleteMapping("/{id}/{token}")
  public ResponseEntity<Map<String, String>> cancelAppointment(
      @PathVariable Long id,
      @PathVariable String token) {

    int result = appointmentService.cancelAppointment(id, token);

    switch (result) {
      case 1:
        return ResponseEntity.ok(
            Map.of("message", "Appointment cancelled successfully"));

      case -1:
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(Map.of("message", "Invalid patient token"));

      case -2:
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(Map.of("message", "Appointment not found"));

      case -3:
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(Map.of("message", "Consulted appointment cannot be cancelled"));

      default:
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Map.of("message", "Unable to cancel appointment"));
    }
  }
}