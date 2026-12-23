package com.project.back_end.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import com.project.back_end.models.Doctor;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

   Doctor findByEmail(String email);
}