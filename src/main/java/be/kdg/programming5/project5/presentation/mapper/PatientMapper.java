package be.kdg.programming5.project5.presentation.mapper;

import be.kdg.programming5.project5.domain.Patient;
import be.kdg.programming5.project5.presentation.dto.PatientCreateDto;
import be.kdg.programming5.project5.presentation.dto.PatientPatchDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface PatientMapper {

    @Mapping(target = "id", source = "id")
    @Mapping(target = "imageUrl", source = "imageUrl")
    @Mapping(target = "patientTypeDisplay", source = "patientTypeDisplay")
    PatientCreateDto toDto(Patient patient);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "doctors", ignore = true)
    @Mapping(target = "appointments", ignore = true)
    @Mapping(target = "familyDoctor", ignore = true)
    @Mapping(target = "imageUrl", ignore = true)
    Patient fromCreateDto(PatientCreateDto dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "doctors", ignore = true)
    @Mapping(target = "appointments", ignore = true)
    @Mapping(target = "familyDoctor", ignore = true)
    @Mapping(target = "imageUrl", ignore = true)
    void updateEntityFromPatchDto(PatientPatchDto dto, @MappingTarget Patient patient);
}
