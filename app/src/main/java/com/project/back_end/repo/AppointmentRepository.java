package com.project.back_end.repo;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.project.back_end.models.Appointment;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

      // Existing methods

      boolean existsByDoctor_IdAndAppointmentTime(
                  Long doctorId, LocalDateTime appointmentTime);

      boolean existsByDoctor_IdAndAppointmentTimeAndIdNot(
                  Long doctorId, LocalDateTime appointmentTime, Long id);

      List<Appointment> findByPatient_IdOrderByAppointmentTimeAsc(Long patientId);

      List<Appointment> findByDoctor_IdAndAppointmentTimeGreaterThanEqualAndAppointmentTimeLessThanOrderByAppointmentTimeAsc(
                  Long doctorId, LocalDateTime start, LocalDateTime end);

      void deleteByDoctor_Id(Long doctorId);

      // Find doctor's appointments within a date and time range.
      // Fetch doctor and availableTimes together.

      @Query("""
                  SELECT DISTINCT a
                  FROM Appointment a
                  LEFT JOIN FETCH a.doctor
                  LEFT JOIN FETCH a.doctor.availableTimes
                  WHERE a.doctor.id = :doctorId
                  AND a.appointmentTime BETWEEN :startTime AND :endTime
                  """)
      List<Appointment> findByDoctorIdAndAppointmentTimeBetween(
                  @Param("doctorId") Long doctorId,
                  @Param("startTime") LocalDateTime startTime,
                  @Param("endTime") LocalDateTime endTime);

      // Search a doctor's appointments by patient name and date range.

      @Query("""
                  SELECT a
                  FROM Appointment a
                  WHERE a.doctor.id = :doctorId
                  AND LOWER(a.patient.name) LIKE LOWER(CONCAT('%', :patientName, '%'))
                  AND a.appointmentTime BETWEEN :startTime AND :endTime
                  """)
      List<Appointment> findByDoctorIdAndPatient_NameContainingIgnoreCaseAndAppointmentTimeBetween(
                  @Param("doctorId") Long doctorId,
                  @Param("patientName") String patientName,
                  @Param("startTime") LocalDateTime startTime,
                  @Param("endTime") LocalDateTime endTime);

      // Delete all appointments belonging to a doctor.

      @Modifying
      @Transactional
      @Query("DELETE FROM Appointment a WHERE a.doctor.id = :doctorId")
      int deleteAllByDoctorId(@Param("doctorId") Long doctorId);

      // Find appointments by patient ID.

      @Query("SELECT a FROM Appointment a WHERE a.patient.id = :patientId")
      List<Appointment> findByPatientId(@Param("patientId") Long patientId);

      // Find a patient's appointments by status.

      List<Appointment> findByPatient_IdAndStatusOrderByAppointmentTimeAsc(
                  Long patientId, int status);

      // Filter appointments by doctor name and patient ID.

      @Query("""
                  SELECT a
                  FROM Appointment a
                  JOIN a.doctor d
                  WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :doctorName, '%'))
                  AND a.patient.id = :patientId
                  """)
      List<Appointment> filterByDoctorNameAndPatientId(
                  @Param("doctorName") String doctorName,
                  @Param("patientId") Long patientId);

      // Filter appointments by doctor name, patient ID and status.

      @Query("""
                  SELECT a
                  FROM Appointment a
                  JOIN a.doctor d
                  WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :doctorName, '%'))
                  AND a.patient.id = :patientId
                  AND a.status = :status
                  """)
      List<Appointment> filterByDoctorNameAndPatientIdAndStatus(
                  @Param("doctorName") String doctorName,
                  @Param("patientId") Long patientId,
                  @Param("status") int status);
}