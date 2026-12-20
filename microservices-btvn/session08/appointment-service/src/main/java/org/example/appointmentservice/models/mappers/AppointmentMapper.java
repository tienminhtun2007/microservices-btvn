package org.example.appointmentservice.models.mappers;

import org.example.appointmentservice.models.dto.requests.AppointmentRequestDTO;
import org.example.appointmentservice.models.dto.responses.AppointmentResponseDTO;
import org.example.appointmentservice.models.entities.Appointment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AppointmentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    Appointment toEntity(AppointmentRequestDTO req);

    AppointmentResponseDTO toResponse(Appointment appointment);

}
