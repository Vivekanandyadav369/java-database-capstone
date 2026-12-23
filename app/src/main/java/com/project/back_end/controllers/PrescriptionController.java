package com.project.back_end.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.project.back_end.models.Prescription;
import com.project.back_end.services.PrescriptionService;

@RestController
@RequestMapping("/prescription")
public class PrescriptionController {

  private final PrescriptionService prescriptionService;

  public PrescriptionController(PrescriptionService prescriptionService) {
    this.prescriptionService = prescriptionService;
  }

  @PostMapping("/{token}")
  public ResponseEntity<Map<String, String>> savePrescription(
      @Valid @RequestBody Prescription prescription,
      @PathVariable String token) {

    int result = prescriptionService.savePrescription(prescription, token);

    switch (result) {
      case 1:
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(Map.of("message", "Prescription saved successfully"));

      case -1:
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(Map.of("message", "Invalid doctor token"));

      case -2:
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(Map.of("message", "Appointment not found"));

      case -3:
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(Map.of("message", "Prescription already exists"));

      default:
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Map.of("message", "Unable to save prescription"));
    }
  }

  @GetMapping("/{appointmentId}/{token}")
  public ResponseEntity<Map<String, Object>> getPrescription(
      @PathVariable Long appointmentId,
      @PathVariable String token) {

    List<Prescription> prescriptions = prescriptionService.getPrescription(appointmentId, token);

    if (prescriptions == null) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(Map.of("message", "Invalid token or appointment access denied"));
    }

    return ResponseEntity.ok(Map.of("prescription", prescriptions));
  }
}