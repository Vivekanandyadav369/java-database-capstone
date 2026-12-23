package com.project.back_end.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.project.back_end.models.Admin;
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

  public String doctorLogin(String email, String password) {
    Doctor doctor = doctorRepository.findByEmail(email);

    if (doctor == null)
      return null;

    String savedPassword = doctor.getPassword();
    boolean validPassword;

    if (savedPassword.startsWith("$2a$")
        || savedPassword.startsWith("$2b$")
        || savedPassword.startsWith("$2y$")) {

      validPassword = passwordEncoder.matches(password, savedPassword);

    } else {
      validPassword = savedPassword.equals(password);

      if (validPassword) {
        doctor.setPassword(passwordEncoder.encode(password));
        doctorRepository.save(doctor);
      }
    }

    if (!validPassword)
      return null;

    return tokenService.generateToken(
        doctor.getEmail(),
        TokenService.ROLE_DOCTOR);
  }

  public int saveDoctor(Doctor doctor, String token) {
    try {
      if (!isAdminTokenValid(token))
        return -1;

      if (doctorRepository.findByEmail(doctor.getEmail()) != null) {
        return -2;
      }

      doctor.setPassword(passwordEncoder.encode(doctor.getPassword()));
      doctorRepository.save(doctor);

      return 1;

    } catch (Exception e) {
      System.out.println("Error saving doctor: " + e.getMessage());
      return 0;
    }
  }

  @Transactional
  public int deleteDoctor(Long id, String token) {
    try {
      if (!isAdminTokenValid(token))
        return -1;

      Doctor doctor = doctorRepository.findById(id).orElse(null);

      if (doctor == null)
        return -2;

      appointmentRepository.deleteByDoctor_Id(id);
      doctorRepository.delete(doctor);

      return 1;

    } catch (Exception e) {
      System.out.println("Error deleting doctor: " + e.getMessage());
      return 0;
    }
  }

  @Transactional(readOnly = true)
  public List<Doctor> filterDoctors(String name, String time, String specialty) {

    List<Doctor> doctors = getDoctors();

    String searchName = cleanFilter(name).toLowerCase();
    String searchTime = cleanFilter(time).toUpperCase();
    String searchSpecialty = cleanFilter(specialty).toLowerCase();

    return doctors.stream()
        .filter(doctor -> doctor.getName().toLowerCase().contains(searchName))
        .filter(doctor -> searchSpecialty.isEmpty()
            || doctor.getSpecialty().equalsIgnoreCase(searchSpecialty))
        .filter(doctor -> {
          if (searchTime.isEmpty())
            return true;

          return doctor.getAvailableTimes().stream().anyMatch(slot -> {
            int hour = Integer.parseInt(slot.substring(0, 2));

            return searchTime.equals("AM") ? hour < 12
                : searchTime.equals("PM") && hour >= 12;
          });
        })
        .toList();
  }

  private String cleanFilter(String value) {
    if (value == null || value.equalsIgnoreCase("null")) {
      return "";
    }
    return value.trim();
  }

  private boolean isAdminTokenValid(String token) {
    try {
      if (!tokenService.isTokenValid(token, TokenService.ROLE_ADMIN)) {
        return false;
      }

      String username = tokenService.extractSubject(token);

      return adminRepository.findByUsername(username) != null;

    } catch (Exception e) {
      return false;
    }
  }
}