package be.kdg.programming5.project5.presentation.controller;

import be.kdg.programming5.project5.domain.*;
import be.kdg.programming5.project5.presentation.viewmodel.PatientEditViewModel;
import be.kdg.programming5.project5.presentation.viewmodel.PatientViewModel;
import be.kdg.programming5.project5.service.ConsultationService;
import be.kdg.programming5.project5.service.DoctorServiceJpa;
import be.kdg.programming5.project5.service.PatientService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Controller
@RequestMapping("/patient")
public class PatientController {

    private final PatientService patientService;
    private final DoctorServiceJpa doctorServiceJpa;
    private final ConsultationService consultationService;
    private final List<Doctor> allDoctors;
    private final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads";

    public PatientController(PatientService patientService, DoctorServiceJpa doctorServiceJpa,
                             ConsultationService consultationService) {
        this.patientService = patientService;
        this.doctorServiceJpa = doctorServiceJpa;
        this.consultationService = consultationService;
        this.allDoctors = doctorServiceJpa.getAllDoctors();

        File uploadFolder = new File(UPLOAD_DIR);
        if (!uploadFolder.exists()) {
            boolean created = uploadFolder.mkdirs();
        }
    }

    @GetMapping
    public String showPatients(Model model) {
        var patients = patientService.getAllPatients();
        patients.forEach(this::preparePatientImage);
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
        patients.forEach(this::preparePatientImage);
        model.addAttribute("patients", patients);
        return "patients";
    }

    @GetMapping("/add")
    public String showAddPatientForm(Model model) {
        model.addAttribute("patientVM", new PatientViewModel());
        model.addAttribute("bloodTypes", BloodType.values());
        model.addAttribute("doctors", allDoctors);
        return "add-patient";
    }

    @PostMapping("/add")
    public String addPatientSubmit(
            @Valid @ModelAttribute("patientVM") PatientViewModel patientVM,
            BindingResult bindingResult,
            Model model
    ) throws IOException {

        if (bindingResult.hasErrors()) {
            model.addAttribute("bloodTypes", BloodType.values());
            model.addAttribute("doctors", allDoctors);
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
        }

        Patient patient = patientVM.toPatient();
        patientService.addPatient(patient);

        if (patientVM.getFamilyDoctor() != null) {
            Consultation initialConsult = new Consultation();
            initialConsult.setPatient(patient);
            initialConsult.setDoctor(patientVM.getFamilyDoctor());
            initialConsult.setConsultationDate(LocalDateTime.now().plusDays(3));
            consultationService.addConsultation(initialConsult);
            //log.debug("Created initial consultation for patient {} with family doctor {}",
            //patient.getId(), patientVM.getFamilyDoctor().getName());
        }

        return "redirect:/patient";
    }

    @GetMapping("/{id}")
    public String showPatientDetails(@PathVariable Integer id, Model model) {
        Patient patient = patientService.getPatientWithRelations(id);
        patient.getDoctors().size();
        patient.getAppointments().size();
        preparePatientImage(patient);

        model.addAttribute("patient", patient);
        model.addAttribute("doctors", patient.getDoctors());
        model.addAttribute("appointments", patient.getAppointments());

        return "details-patient";
    }


    @PostMapping("/{id}/delete")
    public String deletePatient(@PathVariable("id") int id) {
        patientService.deletePatient(id);
        return "redirect:/patient";
    }

    private void preparePatientImage(Patient patient) {
        if (patient.getImageUrl() != null && !patient.getImageUrl().startsWith("/uploads/")) {
            patient.setImageUrl("/uploads/" + patient.getImageUrl());
        }
        if (patient.getImageUrl() != null) {
            Path filePath = Paths.get(System.getProperty("user.dir") + patient.getImageUrl());
            if (!Files.exists(filePath)) {
                patient.setImageUrl(null);
                //log.debug("Patient image not found, cleared URL for patient {}", patient.getId());
            }
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditPatientForm(@PathVariable Integer id, Model model) {
        Patient patient = patientService.getPatientById(id);
        if (patient == null) {
            return "redirect:/patient";
        }

        PatientEditViewModel editVM = new PatientEditViewModel();
        editVM.setName(patient.getName());
        editVM.setAge(patient.getAge());
        editVM.setBloodType(patient.getBloodType());
        editVM.setInsured(patient.isInsured());
        editVM.setInsuranceNumber(patient.getInsuranceNumber());
        editVM.setImageUrl(patient.getImageUrl());

        Integer currentFamilyDoctorId = (patient.getFamilyDoctor() != null)
                ? patient.getFamilyDoctor().getId()
                : null;

        model.addAttribute("patientVM", editVM);
        model.addAttribute("patientId", id);
        model.addAttribute("bloodTypes", BloodType.values());
        model.addAttribute("doctors", allDoctors);
        model.addAttribute("currentFamilyDoctorId", currentFamilyDoctorId);

        return "edit-patient";
    }


    @PostMapping("/{id}/edit")
    public String editPatientSubmit(
            @PathVariable Integer id,
            @Valid @ModelAttribute("patientVM") PatientEditViewModel patientVM,
            @RequestParam(value = "familyDoctorId", required = false) Integer familyDoctorId,
            BindingResult bindingResult,
            Model model
    ) throws IOException {

        if (bindingResult.hasErrors()) {
            model.addAttribute("patientId", id);
            model.addAttribute("bloodTypes", BloodType.values());
            model.addAttribute("doctors", allDoctors);
            return "edit-patient";
        }

        Patient existing = patientService.getPatientById(id);
        if (existing == null) {
            return "redirect:/patient";
        }

        existing.setName(patientVM.getName());
        existing.setAge(patientVM.getAge());
        existing.setBloodType(patientVM.getBloodType());
        existing.setInsured(patientVM.isInsured());
        existing.setInsuranceNumber(patientVM.getInsuranceNumber());

        if (familyDoctorId != null) {
            existing.setFamilyDoctor(doctorServiceJpa.getDoctorById(familyDoctorId));
        } else {
            existing.setFamilyDoctor(null);
        }

        if (patientVM.getImageFile() != null && !patientVM.getImageFile().isEmpty()) {
            String originalFilename = Path.of(patientVM.getImageFile().getOriginalFilename())
                    .getFileName().toString();
            String safeFilename = System.currentTimeMillis() + "_" +
                    originalFilename.replaceAll("[^a-zA-Z0-9\\.\\-]", "_");
            Path targetPath = Paths.get(UPLOAD_DIR, safeFilename);
            Files.copy(patientVM.getImageFile().getInputStream(), targetPath);
            existing.setImageUrl("/uploads/" + safeFilename);
        }

        patientService.updatePatient(existing);
        return "redirect:/patient/" + id;
    }


}