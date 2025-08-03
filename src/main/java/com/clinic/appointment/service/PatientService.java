package com.clinic.appointment.service;

import java.util.List;

import com.clinic.appointment.model.Patient;

public interface PatientService {

    Patient addPatient(Patient patient);

    List<Patient> getAllPatients();
}
