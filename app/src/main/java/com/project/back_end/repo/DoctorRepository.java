package com.project.back_end.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.project.back_end.models.Doctor;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

   // Find doctor by email
   Doctor findByEmail(String email);

   // Search doctors by name
   @Query("""
         SELECT d FROM Doctor d
         WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%'))
         """)
   List<Doctor> findByNameLike(@Param("name") String name);

   // Search doctors by name and specialty
   List<Doctor> findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(
         String name, String specialty);

   // Search doctors by specialty
   List<Doctor> findBySpecialtyIgnoreCase(String specialty);
}