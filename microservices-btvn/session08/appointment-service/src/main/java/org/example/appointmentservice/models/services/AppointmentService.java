package org.example.appointmentservice.models.services;

import org.example.appointmentservice.models.dto.requests.AppointmentRequestDTO;
import org.example.appointmentservice.models.dto.responses.AppointmentResponseDTO;

import java.util.List;

public interface AppointmentService {

    AppointmentResponseDTO create(AppointmentRequestDTO request);

    AppointmentResponseDTO findById(Long id);

    List<AppointmentResponseDTO> findAll();

}
