package com.project.back_end.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.back_end.DTO.AppointmentDTO;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;

@Service
public class AppointmentService {

  private final AppointmentRepository appointmentRepository;
  private final DoctorRepository doctorRepository;
  private final PatientRepository patientRepository;
  private final TokenService tokenService;

  public AppointmentService(
      AppointmentRepository appointmentRepository,
      DoctorRepository doctorRepository,
      PatientRepository patientRepository,
      TokenService tokenService) {

    this.appointmentRepository = appointmentRepository;
    this.doctorRepository = doctorRepository;
    this.patientRepository = patientRepository;
    this.tokenService = tokenService;
  }

  // Book an appointment (Patient only)
  @Transactional
  public int bookAppointment(Appointment appointment, String token) {
    try {

      // Validate Patient JWT
      if (!tokenService.isTokenValid(token, TokenService.ROLE_PATIENT)) {
        return -2;
      }

      String email = tokenService.extractSubject(token);
      Patient patient = patientRepository.findByEmail(email);

      if (patient == null) {
        return -2;
      }

      if (appointment.getDoctor() == null ||
          appointment.getDoctor().getId() == null) {
        return -3;
      }

      Doctor doctor = doctorRepository.findById(
          appointment.getDoctor().getId()).orElse(null);

      if (doctor == null) {
        return -3;
      }

      LocalDateTime appointmentTime = appointment.getAppointmentTime();

      if (appointmentTime == null ||
          !appointmentTime.isAfter(LocalDateTime.now())) {
        return -4;
      }

      String requestedTime = appointmentTime.toLocalTime()
          .format(DateTimeFormatter.ofPattern("HH:mm"));

      boolean available = doctor.getAvailableTimes() != null &&
          doctor.getAvailableTimes().stream()
              .anyMatch(slot -> slot.startsWith(requestedTime + "-"));

      if (!available) {
        return -4;
      }

      if (appointmentRepository.existsByDoctor_IdAndAppointmentTime(
          doctor.getId(), appointmentTime)) {
        return -5;
      }

      appointment.setDoctor(doctor);
      appointment.setPatient(patient);
      appointment.setStatus(0);

      appointmentRepository.save(appointment);

      return 1;

    } catch (Exception e) {
      System.out.println("Error booking appointment: " + e.getMessage());
      return -1;
    }
  }

  // Get patient appointments (Patient or Doctor)
  @Transactional(readOnly = true)
  public List<AppointmentDTO> getPatientAppointments(
      Long patientId, String user, String token) {

    try {

      // Validate token according to the requested user role
      if ("patient".equals(user)) {

        if (!tokenService.isTokenValid(token, TokenService.ROLE_PATIENT)) {
          return null;
        }

      } else if ("doctor".equals(user)) {

        if (!tokenService.isTokenValid(token, TokenService.ROLE_DOCTOR)) {
          return null;
        }

      } else {
        return null;
      }

      String email = tokenService.extractSubject(token);

      List<Appointment> appointments;

      if ("patient".equals(user)) {

        Patient patient = patientRepository.findByEmail(email);

        if (patient == null || !patient.getId().equals(patientId)) {
          return null;
        }

        appointments = appointmentRepository
            .findByPatient_IdOrderByAppointmentTimeAsc(patientId);

      } else {

        Doctor doctor = doctorRepository.findByEmail(email);

        if (doctor == null) {
          return null;
        }

        appointments = appointmentRepository
            .findByPatient_IdOrderByAppointmentTimeAsc(patientId)
            .stream()
            .filter(a -> a.getDoctor().getId().equals(doctor.getId()))
            .toList();
      }

      return appointments.stream()
          .map(AppointmentDTO::new)
          .toList();

    } catch (Exception e) {
      System.out.println("Error fetching patient appointments: " + e.getMessage());
      return null;
    }
  }

  // Filter patient appointments (Patient only)
  @Transactional(readOnly = true)
  public List<AppointmentDTO> filterPatientAppointments(
      String condition, String name, String token) {

    try {

      // Validate Patient JWT
      if (!tokenService.isTokenValid(token, TokenService.ROLE_PATIENT)) {
        return null;
      }

      String email = tokenService.extractSubject(token);
      Patient patient = patientRepository.findByEmail(email);

      if (patient == null) {
        return null;
      }

      String searchName = (name == null || "null".equalsIgnoreCase(name))
          ? ""
          : name.toLowerCase();

      List<Appointment> appointments = appointmentRepository
          .findByPatient_IdOrderByAppointmentTimeAsc(patient.getId());

      return appointments.stream()
          .filter(a -> {

            if ("future".equalsIgnoreCase(condition)) {
              return a.getStatus() == 0;
            }

            if ("past".equalsIgnoreCase(condition)) {
              return a.getStatus() == 1;
            }

            return true;
          })
          .filter(a -> a.getDoctor().getName()
              .toLowerCase().contains(searchName))
          .map(AppointmentDTO::new)
          .toList();

    } catch (Exception e) {
      System.out.println("Error filtering patient appointments: " + e.getMessage());
      return null;
    }
  }

  // Get doctor's appointments (Doctor only)
  @Transactional(readOnly = true)
  public List<Appointment> getDoctorAppointments(
      LocalDate date, String patientName, String token) {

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

      LocalDateTime start = date.atStartOfDay();
      LocalDateTime end = date.plusDays(1).atStartOfDay();

      List<Appointment> appointments = appointmentRepository
          .findByDoctor_IdAndAppointmentTimeGreaterThanEqualAndAppointmentTimeLessThanOrderByAppointmentTimeAsc(
              doctor.getId(), start, end);

      // Load related patient and doctor details
      for (Appointment appointment : appointments) {
        appointment.getDoctor().getAvailableTimes().size();
        appointment.getPatient().getName();
      }

      if (patientName == null || patientName.isBlank()
          || "null".equalsIgnoreCase(patientName)) {
        return appointments;
      }

      String searchName = patientName.toLowerCase();

      return appointments.stream()
          .filter(a -> a.getPatient().getName()
              .toLowerCase().contains(searchName))
          .toList();

    } catch (Exception e) {
      System.out.println("Error fetching doctor appointments: " + e.getMessage());
      return null;
    }
  }

  // Update an appointment (Patient only)
  @Transactional
  public int updateAppointment(Appointment updated, String token) {

    try {

      // Validate Patient JWT
      if (!tokenService.isTokenValid(token, TokenService.ROLE_PATIENT)) {
        return -1;
      }

      String email = tokenService.extractSubject(token);
      Patient patient = patientRepository.findByEmail(email);

      if (patient == null) {
        return -1;
      }

      if (updated.getId() == null) {
        return -2;
      }

      Appointment existing = appointmentRepository.findById(updated.getId())
          .orElse(null);

      if (existing == null ||
          !existing.getPatient().getId().equals(patient.getId())) {
        return -2;
      }

      if (updated.getDoctor() == null ||
          updated.getDoctor().getId() == null) {
        return -3;
      }

      Doctor doctor = doctorRepository.findById(
          updated.getDoctor().getId()).orElse(null);

      if (doctor == null) {
        return -3;
      }

      LocalDateTime time = updated.getAppointmentTime();

      if (time == null || !time.isAfter(LocalDateTime.now())) {
        return -4;
      }

      String requestedTime = time.toLocalTime()
          .format(DateTimeFormatter.ofPattern("HH:mm"));

      boolean available = doctor.getAvailableTimes() != null &&
          doctor.getAvailableTimes().stream()
              .anyMatch(slot -> slot.startsWith(requestedTime + "-"));

      if (!available) {
        return -4;
      }

      if (appointmentRepository.existsByDoctor_IdAndAppointmentTimeAndIdNot(
          doctor.getId(), time, updated.getId())) {
        return -5;
      }

      existing.setDoctor(doctor);
      existing.setAppointmentTime(time);
      existing.setStatus(0);

      appointmentRepository.save(existing);

      return 1;

    } catch (Exception e) {
      System.out.println("Error updating appointment: " + e.getMessage());
      return 0;
    }
  }

  // Cancel an appointment (Patient only)
  @Transactional
  public int cancelAppointment(Long appointmentId, String token) {

    try {
      // Validate Patient JWT
      if (!tokenService.isTokenValid(token, TokenService.ROLE_PATIENT)) {
        return -1;
      }

      String email = tokenService.extractSubject(token);
      Patient patient = patientRepository.findByEmail(email);

      if (patient == null) {
        return -1;
      }

      Appointment appointment = appointmentRepository
          .findById(appointmentId)
          .orElse(null);

      if (appointment == null ||
          !appointment.getPatient().getId().equals(patient.getId())) {
        return -2;
      }

      // Only pending appointments can be cancelled
      if (appointment.getStatus() != 0) {
        return -3;
      }

      appointmentRepository.delete(appointment);

      return 1;

    } catch (Exception e) {
      System.out.println("Error cancelling appointment: " + e.getMessage());
      return 0;
    }
  }
}