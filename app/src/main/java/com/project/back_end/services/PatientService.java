package com.project.back_end.services;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.project.back_end.models.Patient;
import com.project.back_end.repo.PatientRepository;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final TokenService tokenService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public PatientService(PatientRepository patientRepository, TokenService tokenService) {
        this.patientRepository = patientRepository;
        this.tokenService = tokenService;
    }

    public boolean patientExists(String email, String phone) {
        return patientRepository.findByEmailOrPhone(email, phone) != null;
    }

    public int createPatient(Patient patient) {
        try {
            patient.setPassword(passwordEncoder.encode(patient.getPassword()));
            patientRepository.save(patient);
            return 1;
        } catch (Exception e) {
            System.out.println("Error creating patient: " + e.getMessage());
            return 0;
        }
    }

    public String loginPatient(String email, String password) {
        Patient patient = patientRepository.findByEmail(email);

        if (patient == null) {
            return null;
        }

        if (!passwordEncoder.matches(password, patient.getPassword())) {
            return null;
        }

        return tokenService.generateToken(
                patient.getEmail(),
                TokenService.ROLE_PATIENT);
    }

    public Patient getPatientDetails(String token) {
        try {
            if (!tokenService.isTokenValid(token, TokenService.ROLE_PATIENT)) {
                return null;
            }

            String email = tokenService.extractSubject(token);

            return patientRepository.findByEmail(email);

        } catch (Exception e) {
            System.out.println("Error getting patient details: " + e.getMessage());
            return null;
        }
    }
}