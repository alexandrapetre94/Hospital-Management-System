package be.kdg.programming5.project5.presentation.controller.api;

import be.kdg.programming5.project5.domain.Patient;
import be.kdg.programming5.project5.service.PatientService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patient")
public class PatientControllerApi {

    private final PatientService patientService;

    public PatientControllerApi(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Patient> getPatient(@PathVariable int id) {
        Patient patient = patientService.getPatientById(id);
        if (patient == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(patient);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Patient>> search(@RequestParam String name) {
        List<Patient> results = patientService.searchPatientsByLastName(name);
        return ResponseEntity.ok(results);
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
