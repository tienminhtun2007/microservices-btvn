package org.example.patientservice.models.services;

import org.example.patientservice.models.dto.requests.PatientRequestDTO;
import org.example.patientservice.models.dto.responses.PatientResponseDTO;

import java.util.List;

public interface PatientService {

    PatientResponseDTO create(PatientRequestDTO request);

    PatientResponseDTO findById(Long id);

    List<PatientResponseDTO> findAll();

}
