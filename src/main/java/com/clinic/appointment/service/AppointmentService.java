package com.clinic.appointment.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.clinic.appointment.model.Appointment;

public interface AppointmentService {

    Appointment createAppointment(Appointment appointment);

    List<Appointment> getAllAppointments();

    List<Appointment> getAppointmentsByDoctor(Long doctorId);

    List<LocalDateTime> getAvailableSlotsByDate(Long doctorId, LocalDate date);

}
