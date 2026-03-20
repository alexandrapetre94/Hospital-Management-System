package be.kdg.programming5.project5.presentation.controller.api;

import be.kdg.programming5.project5.domain.Patient;
import be.kdg.programming5.project5.presentation.dto.PatientCreateDto;
import be.kdg.programming5.project5.presentation.dto.PatientPatchDto;
import be.kdg.programming5.project5.presentation.mapper.PatientMapper;
import be.kdg.programming5.project5.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping(value = "/api/patient", produces = MediaType.APPLICATION_JSON_VALUE)
public class PatientControllerApi {

    private final PatientService patientService;
    private final PatientMapper patientMapper;

    public PatientControllerApi(PatientService patientService, PatientMapper patientMapper) {
        this.patientService = patientService;
        this.patientMapper = patientMapper;
    }

    @GetMapping("/{id}")
    public ResponseEntity<PatientCreateDto> getPatient(@PathVariable int id) {
        Patient patient = patientService.getPatientById(id);
        if (patient == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(patientMapper.toDto(patient));
    }

    @GetMapping("/search")
    public ResponseEntity<List<PatientCreateDto>> search(@RequestParam String name) {
        List<Patient> results = patientService.searchPatientsByLastName(name);
        List<PatientCreateDto> dtoList = results.stream()
                .map(patientMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtoList);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PatientCreateDto> createPatient(
            @Valid @RequestBody PatientCreateDto createDto) {

        Patient patient = patientMapper.fromCreateDto(createDto);
        patientService.addPatient(patient);

        Patient saved = patientService.getPatientById(patient.getId());
        PatientCreateDto responseBody = patientMapper.toDto(saved);

        return ResponseEntity.status(HttpStatus.CREATED).body(responseBody);
    }

    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PatientCreateDto> patchPatient(
            @PathVariable int id,
            @Valid @RequestBody PatientPatchDto patchDto) {

        Patient existing = patientService.getPatientById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        patientMapper.updateEntityFromPatchDto(patchDto, existing);
        patientService.updatePatient(existing);

        PatientCreateDto responseBody = patientMapper.toDto(existing);
        return ResponseEntity.ok(responseBody);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePatient(@PathVariable int id) {
        Patient patient = patientService.getPatientById(id);
        if (patient == null) {
            return ResponseEntity.notFound().build();
        }
        patientService.deletePatient(id);
        return ResponseEntity.noContent().build();
    }
}
