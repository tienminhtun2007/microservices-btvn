package org.example.doctorservice.models.mappers;

import org.example.doctorservice.models.dto.requests.DoctorRequestDTO;
import org.example.doctorservice.models.dto.responses.DoctorResponseDTO;
import org.example.doctorservice.models.entities.Doctor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DoctorMapper {

    @Mapping(target = "id", ignore = true)
    Doctor toEntity(DoctorRequestDTO req);

    DoctorResponseDTO toResponse(Doctor doctor);

}
