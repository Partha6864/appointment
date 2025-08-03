package com.clinic.appointment.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinic.appointment.exception.DoubleBookingException;
import com.clinic.appointment.exception.ResourceNotFoundException;
import com.clinic.appointment.exception.SlotNotAvailableException;
import com.clinic.appointment.model.Appointment;
import com.clinic.appointment.model.Doctor;
import com.clinic.appointment.model.Patient;
import com.clinic.appointment.repository.AppointmentRepository;
import com.clinic.appointment.repository.DoctorRepository;
import com.clinic.appointment.repository.PatientRepository;
import com.clinic.appointment.service.AppointmentService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    @Override
    @Transactional
    public Appointment createAppointment(Appointment appointment) {
        Doctor doctor = appointment.getDoctor();
        Patient patient = appointment.getPatient();
        LocalDateTime slot = appointment.getSlot();

        Doctor existingDoctor = doctorRepository.findById(doctor.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + doctor.getId()));

        patientRepository.findById(patient.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + patient.getId()));

        if (!existingDoctor.getAvailableSlots().contains(slot)) {
            throw new SlotNotAvailableException("Slot " + slot + " is not available for booking");
        }

        if (appointmentRepository.existsByDoctorIdAndSlot(doctor.getId(), slot)) {
            throw new DoubleBookingException("Slot " + slot + " is already booked");
        }

        return appointmentRepository.save(appointment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Appointment> getAppointmentsByDoctor(Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LocalDateTime> getAvailableSlotsByDate(Long doctorId, LocalDate date) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + doctorId));

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

        Set<LocalDateTime> bookedSlots = new HashSet<>(
                appointmentRepository.findBookedSlotsByDoctorAndDate(doctorId, startOfDay, endOfDay));

        return doctor.getAvailableSlots().stream()
                .filter(slot -> slot.toLocalDate().equals(date))
                .filter(slot -> !bookedSlots.contains(slot)).toList();
    }

}
