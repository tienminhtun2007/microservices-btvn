package org.example.appointmentservice.models.services.impl;

import org.example.appointmentservice.exceptions.ResourceNotFoundException;
import org.example.appointmentservice.exceptions.ServiceUnavailableException;
import org.example.appointmentservice.models.constants.AppointmentStatus;
import org.example.appointmentservice.models.dto.requests.AppointmentRequestDTO;
import org.example.appointmentservice.models.dto.responses.AppointmentResponseDTO;
import org.example.appointmentservice.models.entities.Appointment;
import org.example.appointmentservice.models.mappers.AppointmentMapper;
import org.example.appointmentservice.models.repositories.AppointmentRepository;
import org.example.appointmentservice.models.services.AppointmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {
    private static final String PATIENT_SERVICE_URL = "http://patient-service/api/v1/patients/";
    private static final String DOCTOR_SERVICE_URL = "http://doctor-service/api/v1/doctors/";

    private final AppointmentRepository appointmentRepository;
    private final AppointmentMapper appointmentMapper;
    private final RestTemplate restTemplate;

    @Override
    public AppointmentResponseDTO create(AppointmentRequestDTO request) {
        checkPatientExists(request.patientId());
        checkDoctorExists(request.doctorId());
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

    private void checkPatientExists(Long patientId) {
        try {
            restTemplate.getForObject(PATIENT_SERVICE_URL + patientId, Object.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Bệnh nhân với ID " + patientId + " không tồn tại trên hệ thống!");
        } catch (Exception ex) {
            log.error("Không thể kết nối tới patient-service: {}", ex.getMessage());
            throw new ServiceUnavailableException("Hệ thống quản lý bệnh nhân hiện không khả dụng. Vui lòng đặt lịch sau!");
        }
    }

    private void checkDoctorExists(Long doctorId) {
        try {
            restTemplate.getForObject(DOCTOR_SERVICE_URL + doctorId, Object.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Bác sĩ với ID " + doctorId + " không tồn tại trên hệ thống!");
        } catch (Exception ex) {
            log.error("Không thể kết nối tới doctor-service: {}", ex.getMessage());
            throw new ServiceUnavailableException("Hệ thống quản lý bác sĩ hiện không khả dụng. Vui lòng đặt lịch sau!");
        }
    }
}
