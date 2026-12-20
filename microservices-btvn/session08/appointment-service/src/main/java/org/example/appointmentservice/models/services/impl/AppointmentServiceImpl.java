package org.example.appointmentservice.models.services.impl;

import org.example.appointmentservice.clients.DoctorClient;
import org.example.appointmentservice.clients.PatientClient;
import org.example.appointmentservice.exceptions.ResourceNotFoundException;
import org.example.appointmentservice.models.constants.AppointmentStatus;
import org.example.appointmentservice.models.dto.requests.AppointmentRequestDTO;
import org.example.appointmentservice.models.dto.responses.AppointmentResponseDTO;
import org.example.appointmentservice.models.entities.Appointment;
import org.example.appointmentservice.models.mappers.AppointmentMapper;
import org.example.appointmentservice.models.repositories.AppointmentRepository;
import org.example.appointmentservice.models.services.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final AppointmentMapper appointmentMapper;
    private final PatientClient patientClient;
    private final DoctorClient doctorClient;

    @Override
    public AppointmentResponseDTO create(AppointmentRequestDTO request) {
        patientClient.checkPatientExists(request.patientId());
        doctorClient.checkDoctorExists(request.doctorId());
        Appointment appointment = appointmentMapper.toEntity(request);
        appointment.setStatus(AppointmentStatus.PENDING);
        return appointmentMapper.toResponse(appointmentRepository.save(appointment));
    }

    @Override
    public AppointmentResponseDTO findById(Long id) {
        return appointmentRepository.findById(id)
                .map(appointmentMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Lịch khám với ID " + id + " không tồn tại trên hệ thống!"));
    }

    @Override
    public List<AppointmentResponseDTO> findAll() {
        return appointmentRepository.findAll().stream().map(appointmentMapper::toResponse).toList();
    }
}
