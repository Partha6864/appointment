package com.clinic.appointment.service;

import java.util.List;

import com.clinic.appointment.model.Doctor;

public interface DoctorService {
    Doctor addDoctor(Doctor doctor);

    List<Doctor> getAllDoctors();

    Doctor getDoctorById(Long id);
}
