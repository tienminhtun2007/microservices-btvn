package org.example.patientservice.models.services.impl;

import org.example.patientservice.exceptions.ResourceNotFoundException;
import org.example.patientservice.models.dto.requests.PatientRequestDTO;
import org.example.patientservice.models.dto.responses.PatientResponseDTO;
import org.example.patientservice.models.mappers.PatientMapper;
import org.example.patientservice.models.repositories.PatientRepository;
import org.example.patientservice.models.services.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {
    private final PatientRepository patientRepository;
    private final PatientMapper patientMapper;

    @Override
    public PatientResponseDTO create(PatientRequestDTO request) {
        return patientMapper.toResponse(patientRepository.save(patientMapper.toEntity(request)));
    }

    @Override
    public PatientResponseDTO findById(Long id) {
        return patientRepository.findById(id)
                .map(patientMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Bệnh nhân với ID " + id + " không tồn tại trên hệ thống!"));
    }

    @Override
    public List<PatientResponseDTO> findAll() {
        return patientRepository.findAll().stream().map(patientMapper::toResponse).toList();
    }
}
