package com.clinic.appointment.repository;

import com.clinic.appointment.model.Appointment;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByDoctorId(Long doctorId);

    boolean existsByDoctorIdAndSlot(Long doctorId, LocalDateTime slot);

    @Query("SELECT a.slot FROM Appointment a WHERE a.doctor.id = :doctorId AND a.slot BETWEEN :start AND :end")
    List<LocalDateTime> findBookedSlotsByDoctorAndDate(
            @Param("doctorId") Long doctorId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);
}
