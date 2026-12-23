package com.project.back_end.repo;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.project.back_end.models.Appointment;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

      boolean existsByDoctor_IdAndAppointmentTime(
                  Long doctorId, LocalDateTime appointmentTime);

      boolean existsByDoctor_IdAndAppointmentTimeAndIdNot(
                  Long doctorId, LocalDateTime appointmentTime, Long id);

      List<Appointment> findByPatient_IdOrderByAppointmentTimeAsc(Long patientId);

      List<Appointment> findByDoctor_IdAndAppointmentTimeGreaterThanEqualAndAppointmentTimeLessThanOrderByAppointmentTimeAsc(
                  Long doctorId, LocalDateTime start, LocalDateTime end);

      void deleteByDoctor_Id(Long doctorId);
}