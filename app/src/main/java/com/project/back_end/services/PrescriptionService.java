package com.project.back_end.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.Prescription;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PrescriptionRepository;

@Service
public class PrescriptionService {

  private final PrescriptionRepository prescriptionRepository;
  private final AppointmentRepository appointmentRepository;
  private final DoctorRepository doctorRepository;
  private final TokenService tokenService;

  public PrescriptionService(
      PrescriptionRepository prescriptionRepository,
      AppointmentRepository appointmentRepository,
      DoctorRepository doctorRepository,
      TokenService tokenService) {

    this.prescriptionRepository = prescriptionRepository;
    this.appointmentRepository = appointmentRepository;
    this.doctorRepository = doctorRepository;
    this.tokenService = tokenService;
  }

  // Save prescription (Doctor only)
  public int savePrescription(Prescription prescription, String token) {

    try {

      // Validate Doctor JWT
      if (!tokenService.isTokenValid(token, TokenService.ROLE_DOCTOR)) {
        return -1;
      }

      String email = tokenService.extractSubject(token);
      Doctor doctor = doctorRepository.findByEmail(email);

      if (doctor == null) {
        return -1;
      }

      if (prescription.getAppointmentId() == null) {
        return -2;
      }

      Appointment appointment = appointmentRepository
          .findById(prescription.getAppointmentId()).orElse(null);

      // Verify that the appointment belongs to this doctor
      if (appointment == null ||
          !appointment.getDoctor().getId().equals(doctor.getId())) {
        return -2;
      }

      // Prevent duplicate prescriptions
      List<Prescription> existing = prescriptionRepository
          .findByAppointmentId(prescription.getAppointmentId());

      if (!existing.isEmpty()) {
        return -3;
      }

      // Set patient name using appointment information
      prescription.setPatientName(appointment.getPatient().getName());

      prescriptionRepository.save(prescription);

      // Mark appointment as completed
      appointment.setStatus(1);
      appointmentRepository.save(appointment);

      return 1;

    } catch (Exception e) {
      System.out.println("Error saving prescription: " + e.getMessage());
      return 0;
    }
  }

  // Get prescription (Doctor only)
  public List<Prescription> getPrescription(Long appointmentId, String token) {

    try {

      // Validate Doctor JWT
      if (!tokenService.isTokenValid(token, TokenService.ROLE_DOCTOR)) {
        return null;
      }

      String email = tokenService.extractSubject(token);
      Doctor doctor = doctorRepository.findByEmail(email);

      if (doctor == null) {
        return null;
      }

      Appointment appointment = appointmentRepository
          .findById(appointmentId).orElse(null);

      // Verify that the appointment belongs to this doctor
      if (appointment == null ||
          !appointment.getDoctor().getId().equals(doctor.getId())) {
        return null;
      }

      return prescriptionRepository.findByAppointmentId(appointmentId);

    } catch (Exception e) {
      System.out.println("Error fetching prescription: " + e.getMessage());
      return null;
    }
  }
}