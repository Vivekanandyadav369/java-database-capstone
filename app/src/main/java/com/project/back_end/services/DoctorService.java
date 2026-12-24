package com.project.back_end.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.repo.AdminRepository;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;

@Service
public class DoctorService {

  private final DoctorRepository doctorRepository;
  private final AppointmentRepository appointmentRepository;
  private final AdminRepository adminRepository;
  private final TokenService tokenService;

  private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

  public DoctorService(
      DoctorRepository doctorRepository,
      AppointmentRepository appointmentRepository,
      AdminRepository adminRepository,
      TokenService tokenService) {

    this.doctorRepository = doctorRepository;
    this.appointmentRepository = appointmentRepository;
    this.adminRepository = adminRepository;
    this.tokenService = tokenService;
  }

  // Get all doctors
  @Transactional(readOnly = true)
  public List<Doctor> getDoctors() {

    List<Doctor> doctors = doctorRepository.findAll();

    for (Doctor doctor : doctors) {
      if (doctor.getAvailableTimes() != null) {
        doctor.getAvailableTimes().size();
      }
    }

    return doctors;
  }

  // Doctor login
  public String doctorLogin(String email, String password) {

    Doctor doctor = doctorRepository.findByEmail(email);

    if (doctor == null) {
      return null;
    }

    String savedPassword = doctor.getPassword();
    boolean validPassword;

    if (savedPassword.startsWith("$2a$")
        || savedPassword.startsWith("$2b$")
        || savedPassword.startsWith("$2y$")) {

      validPassword = passwordEncoder.matches(password, savedPassword);

    } else {

      // Support old plain-text passwords and upgrade them to BCrypt.
      validPassword = savedPassword.equals(password);

      if (validPassword) {
        doctor.setPassword(passwordEncoder.encode(password));
        doctorRepository.save(doctor);
      }
    }

    if (!validPassword) {
      return null;
    }

    return tokenService.generateToken(
        doctor.getEmail(),
        TokenService.ROLE_DOCTOR);
  }

  // Add a doctor (Admin only)
  public int saveDoctor(Doctor doctor, String token) {

    try {

      if (!isAdminTokenValid(token)) {
        return -1;
      }

      if (doctorRepository.findByEmail(doctor.getEmail()) != null) {
        return -2;
      }

      doctor.setPassword(
          passwordEncoder.encode(doctor.getPassword()));

      doctorRepository.save(doctor);

      return 1;

    } catch (Exception e) {
      System.out.println("Error saving doctor: " + e.getMessage());
      return 0;
    }
  }

  // Delete a doctor (Admin only)
  @Transactional
  public int deleteDoctor(Long id, String token) {

    try {

      if (!isAdminTokenValid(token)) {
        return -1;
      }

      Doctor doctor = doctorRepository.findById(id).orElse(null);

      if (doctor == null) {
        return -2;
      }

      // Delete associated appointments first.
      appointmentRepository.deleteByDoctor_Id(id);

      doctorRepository.delete(doctor);

      return 1;

    } catch (Exception e) {
      System.out.println("Error deleting doctor: " + e.getMessage());
      return 0;
    }
  }

  // Filter doctors by name, time and specialty
  @Transactional(readOnly = true)
  public List<Doctor> filterDoctors(
      String name, String time, String specialty) {

    List<Doctor> doctors = getDoctors();

    String searchName = cleanFilter(name).toLowerCase();
    String searchTime = cleanFilter(time).toUpperCase();
    String searchSpecialty = cleanFilter(specialty).toLowerCase();

    return doctors.stream()

        .filter(doctor -> doctor.getName().toLowerCase().contains(searchName))

        .filter(doctor -> searchSpecialty.isEmpty()
            || doctor.getSpecialty().equalsIgnoreCase(searchSpecialty))

        .filter(doctor -> {

          if (searchTime.isEmpty()) {
            return true;
          }

          if (doctor.getAvailableTimes() == null) {
            return false;
          }

          return doctor.getAvailableTimes().stream().anyMatch(slot -> {

            try {

              LocalTime slotTime = LocalTime.parse(
                  slot.split("-", 2)[0].trim(),
                  DateTimeFormatter.ofPattern("HH:mm"));

              int hour = slotTime.getHour();

              return searchTime.equals("AM")
                  ? hour < 12
                  : searchTime.equals("PM") && hour >= 12;

            } catch (Exception e) {
              return false;
            }
          });
        })
        .toList();
  }

  // Get doctor availability for a particular date
  @Transactional(readOnly = true)
  public List<String> getDoctorAvailability(
      Long doctorId, LocalDate date) {

    try {

      if (date == null) {
        return List.of();
      }

      Doctor doctor = doctorRepository.findById(doctorId)
          .orElse(null);

      if (doctor == null || doctor.getAvailableTimes() == null) {
        return List.of();
      }

      LocalDateTime start = date.atStartOfDay();
      LocalDateTime end = date.plusDays(1).atStartOfDay();

      List<Appointment> appointments = appointmentRepository
          .findByDoctor_IdAndAppointmentTimeGreaterThanEqualAndAppointmentTimeLessThanOrderByAppointmentTimeAsc(
              doctorId, start, end);

      // Store the start times of already booked appointments.
      Set<LocalTime> bookedTimes = new HashSet<>();

      for (Appointment appointment : appointments) {
        if (appointment.getAppointmentTime() != null) {
          bookedTimes.add(
              appointment.getAppointmentTime().toLocalTime());
        }
      }

      // Return only slots that are not already booked.
      return doctor.getAvailableTimes().stream()
          .filter(slot -> {

            try {

              LocalTime slotStart = LocalTime.parse(
                  slot.split("-", 2)[0].trim(),
                  DateTimeFormatter.ofPattern("HH:mm"));

              return !bookedTimes.contains(slotStart);

            } catch (Exception e) {
              return false;
            }
          })
          .toList();

    } catch (Exception e) {
      System.out.println(
          "Error fetching doctor availability: " + e.getMessage());

      return List.of();
    }
  }

  // Update doctor details (Admin only)
  @Transactional
  public int updateDoctor(Doctor updated, String token) {

    try {

      if (!isAdminTokenValid(token)) {
        return -1;
      }

      if (updated == null || updated.getId() == null) {
        return -2;
      }

      Doctor existing = doctorRepository.findById(updated.getId())
          .orElse(null);

      if (existing == null) {
        return -2;
      }

      // Update email after checking for duplicates.
      if (updated.getEmail() != null
          && !updated.getEmail().isBlank()
          && !updated.getEmail().equalsIgnoreCase(existing.getEmail())) {

        Doctor emailOwner = doctorRepository.findByEmail(
            updated.getEmail());

        if (emailOwner != null
            && !emailOwner.getId().equals(existing.getId())) {
          return -3;
        }

        existing.setEmail(updated.getEmail().trim());
      }

      if (updated.getName() != null) {
        existing.setName(updated.getName());
      }

      if (updated.getSpecialty() != null) {
        existing.setSpecialty(updated.getSpecialty());
      }

      if (updated.getPhone() != null) {
        existing.setPhone(updated.getPhone());
      }

      if (updated.getAvailableTimes() != null) {
        existing.setAvailableTimes(updated.getAvailableTimes());
      }

      // Update password only when a new password is provided.
      if (updated.getPassword() != null
          && !updated.getPassword().isBlank()) {

        existing.setPassword(
            passwordEncoder.encode(updated.getPassword()));
      }

      doctorRepository.save(existing);

      return 1;

    } catch (Exception e) {
      System.out.println("Error updating doctor: " + e.getMessage());
      return 0;
    }
  }

  // Clean filter input
  private String cleanFilter(String value) {

    if (value == null || value.equalsIgnoreCase("null")) {
      return "";
    }

    return value.trim();
  }

  // Validate Admin JWT and verify the admin exists
  private boolean isAdminTokenValid(String token) {

    try {

      if (!tokenService.isTokenValid(
          token, TokenService.ROLE_ADMIN)) {
        return false;
      }

      String username = tokenService.extractSubject(token);

      return adminRepository.findByUsername(username) != null;

    } catch (Exception e) {
      return false;
    }
  }
}