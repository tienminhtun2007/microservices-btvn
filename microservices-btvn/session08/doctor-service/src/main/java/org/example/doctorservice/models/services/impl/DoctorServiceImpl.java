package org.example.doctorservice.models.services.impl;

import org.example.doctorservice.exceptions.ResourceNotFoundException;
import org.example.doctorservice.models.dto.requests.DoctorRequestDTO;
import org.example.doctorservice.models.dto.responses.DoctorResponseDTO;
import org.example.doctorservice.models.mappers.DoctorMapper;
import org.example.doctorservice.models.repositories.DoctorRepository;
import org.example.doctorservice.models.services.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorServiceImpl implements DoctorService {
    private final DoctorRepository doctorRepository;
    private final DoctorMapper doctorMapper;

    @Override
    public List<DoctorResponseDTO> findAll() {
        return doctorRepository.findAll().stream().map(doctorMapper::toResponse).toList();
    }

    @Override
    public List<DoctorResponseDTO> search(String keyword) {
        return doctorRepository.findByNameContainingIgnoreCaseOrSpecializationContainingIgnoreCase(keyword, keyword)
                .stream().map(doctorMapper::toResponse).toList();
    }

    @Override
    public DoctorResponseDTO findById(Long id) {
        return doctorRepository.findById(id)
                .map(doctorMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Bác sĩ với ID " + id + " không tồn tại trên hệ thống!"));
    }

    @Override
    public DoctorResponseDTO create(DoctorRequestDTO request) {
        return doctorMapper.toResponse(doctorRepository.save(doctorMapper.toEntity(request)));
    }
}
