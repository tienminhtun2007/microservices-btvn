package org.example.doctorservice.models.services;

import org.example.doctorservice.models.dto.requests.DoctorRequestDTO;
import org.example.doctorservice.models.dto.responses.DoctorResponseDTO;

import java.util.List;

public interface DoctorService {

    List<DoctorResponseDTO> findAll();

    DoctorResponseDTO findById(Long id);

    DoctorResponseDTO create(DoctorRequestDTO request);

}
