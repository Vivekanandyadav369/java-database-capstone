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

  public int savePrescription(Prescription prescription, String token) {
    try {
      String email = tokenService.extractEmail(token);
      Doctor doctor = doctorRepository.findByEmail(email);

      if (doctor == null) {
        return -1;
      }

      if (prescription.getAppointmentId() == null) {
        return -2;
      }

      Appointment appointment = appointmentRepository
          .findById(prescription.getAppointmentId()).orElse(null);

      if (appointment == null ||
          !appointment.getDoctor().getId().equals(doctor.getId())) {
        return -2;
      }

      List<Prescription> existing = prescriptionRepository
          .findByAppointmentId(prescription.getAppointmentId());

      if (!existing.isEmpty()) {
        return -3;
      }

      prescription.setPatientName(appointment.getPatient().getName());
      prescriptionRepository.save(prescription);

      appointment.setStatus(1);
      appointmentRepository.save(appointment);

      return 1;

    } catch (Exception e) {
      System.out.println("Error saving prescription: " + e.getMessage());
      return 0;
    }
  }

  public List<Prescription> getPrescription(Long appointmentId, String token) {
    try {
      String email = tokenService.extractEmail(token);
      Doctor doctor = doctorRepository.findByEmail(email);

      if (doctor == null) {
        return null;
      }

      Appointment appointment = appointmentRepository
          .findById(appointmentId).orElse(null);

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