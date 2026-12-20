package org.example.patientservice.models.mappers;

import org.example.patientservice.models.dto.requests.PatientRequestDTO;
import org.example.patientservice.models.dto.responses.PatientResponseDTO;
import org.example.patientservice.models.entities.Patient;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PatientMapper {

    @Mapping(target = "id", ignore = true)
    Patient toEntity(PatientRequestDTO req);

    PatientResponseDTO toResponse(Patient patient);

}
