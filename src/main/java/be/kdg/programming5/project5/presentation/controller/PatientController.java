package be.kdg.programming5.project5.presentation.controller;

import be.kdg.programming5.project5.domain.BloodType;
import be.kdg.programming5.project5.domain.InsuredPatient;
import be.kdg.programming5.project5.domain.Patient;
import be.kdg.programming5.project5.presentation.viewmodel.PatientViewModel;
import be.kdg.programming5.project5.service.PatientService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Slf4j
@Controller
@RequestMapping("/patient")
public class PatientController {

    private final PatientService patientService;
    private final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads";

    public PatientController(PatientService patientService) {
        this.patientService = patientService;

        File uploadFolder = new File(UPLOAD_DIR);
        if (!uploadFolder.exists()) {
            boolean created = uploadFolder.mkdirs();
            if (created) log.info("Created upload folder at {}", UPLOAD_DIR);
            else log.warn("Failed to create upload folder at {}", UPLOAD_DIR);
        }
    }

    @GetMapping
    public String showPatients(Model model) {
        var patients = patientService.getAllPatients();
        for (var p : patients) {
            if (p.getImageUrl() != null && !p.getImageUrl().startsWith("/uploads/")) {
                p.setImageUrl("/uploads/" + p.getImageUrl());
            }
            if (p.getImageUrl() != null) {
                Path filePath = Paths.get(System.getProperty("user.dir") + p.getImageUrl());
                if (!Files.exists(filePath)) p.setImageUrl(null);
            }
        }
        model.addAttribute("patients", patients);
        return "patients";
    }

    @GetMapping("/ordered")
    public String showPatientsOrdered(Model model) {
        List<?> patients = patientService.getAllPatientsOrdered();
        model.addAttribute("patients", patients);
        return "patients";
    }

    @GetMapping("/search")
    public String searchPatients(@RequestParam String name, Model model) {
        List<Patient> patients = patientService.getPatientsByLastName(name);

        for (var p : patients) {
            if (p.getImageUrl() != null && !p.getImageUrl().startsWith("/uploads/")) {
                p.setImageUrl("/uploads/" + p.getImageUrl());
            }
            if (p.getImageUrl() != null) {
                Path filePath = Paths.get(System.getProperty("user.dir") + p.getImageUrl());
                if (!Files.exists(filePath)) p.setImageUrl(null);
            }
        }

        model.addAttribute("patients", patients);
        return "patients";
    }

    @GetMapping("/add")
    public String showAddPatientForm(Model model) {
        model.addAttribute("patientVM", new PatientViewModel());
        model.addAttribute("bloodTypes", BloodType.values());
        return "add-patient";
    }

    @PostMapping("/add")
    public String addPatientSubmit(
            @Valid @ModelAttribute("patientVM") PatientViewModel patientVM,
            org.springframework.validation.BindingResult bindingResult,
            Model model
    ) throws IOException {

        if (bindingResult.hasErrors()) {
            model.addAttribute("bloodTypes", BloodType.values());
            return "add-patient";
        }

        if (patientVM.getImageFile() != null && !patientVM.getImageFile().isEmpty()) {
            String originalFilename = Path.of(patientVM.getImageFile().getOriginalFilename())
                    .getFileName().toString();
            String safeFilename = System.currentTimeMillis() + "_" +
                    originalFilename.replaceAll("[^a-zA-Z0-9\\.\\-]", "_");

            Path targetPath = Paths.get(UPLOAD_DIR, safeFilename);
            Files.copy(patientVM.getImageFile().getInputStream(), targetPath);

            patientVM.setImageUrl("/uploads/" + safeFilename);
            log.info("Saved patient image to {}", targetPath.toAbsolutePath());
        }

        patientService.addPatient(patientVM.toPatient());

        return "redirect:/patient";
    }

    @GetMapping("/{id}")
    public String showPatientDetails(@PathVariable("id") int id, Model model) {
        var patient = patientService.getPatientWithRelations(id);
        if (patient == null) return "redirect:/patient";

        if (patient.getImageUrl() != null && !patient.getImageUrl().startsWith("/uploads/")) {
            patient.setImageUrl("/uploads/" + patient.getImageUrl());
        }

        model.addAttribute("patient", patient);
        model.addAttribute("doctors", patient.getDoctors());
        model.addAttribute("appointments", patient.getAppointments());

        if (patient instanceof InsuredPatient insured) {
            model.addAttribute("insuranceNumber", insured.getInsuranceNumber());
        }

        return "details-patient";
    }

    @PostMapping("/{id}/delete")
    public String deletePatient(@PathVariable("id") int id) {
        patientService.deletePatient(id);
        return "redirect:/patient";
    }
}