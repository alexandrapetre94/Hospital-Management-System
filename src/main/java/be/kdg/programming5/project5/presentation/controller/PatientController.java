package be.kdg.programming5.project5.presentation.controller;

import be.kdg.programming5.project5.domain.BloodType;
import be.kdg.programming5.project5.domain.Consultation;
import be.kdg.programming5.project5.domain.Doctor;
import be.kdg.programming5.project5.domain.Patient;
import be.kdg.programming5.project5.presentation.viewmodel.PatientEditViewModel;
import be.kdg.programming5.project5.presentation.viewmodel.PatientViewModel;
import be.kdg.programming5.project5.repository.UserAccountRepository;
import be.kdg.programming5.project5.service.ConsultationService;
import be.kdg.programming5.project5.service.DoctorServiceJpa;
import be.kdg.programming5.project5.service.PatientService;
import be.kdg.programming5.project5.service.interfaces.AppointmentServiceInterface;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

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
    private final UserAccountRepository userAccountRepository;
    private final AppointmentServiceInterface appointmentService;
    private final List<Doctor> allDoctors;
    private final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads";

    public PatientController(PatientService patientService,
                             DoctorServiceJpa doctorServiceJpa,
                             ConsultationService consultationService,
                             UserAccountRepository userAccountRepository,
                             AppointmentServiceInterface appointmentService) {
        this.patientService = patientService;
        this.doctorServiceJpa = doctorServiceJpa;
        this.consultationService = consultationService;
        this.userAccountRepository = userAccountRepository;
        this.appointmentService = appointmentService;
        this.allDoctors = doctorServiceJpa.getAllDoctors();

        File uploadFolder = new File(UPLOAD_DIR);
        if (!uploadFolder.exists()) {
            uploadFolder.mkdirs();
        }
    }

    @GetMapping
    public String showPatients(Model model, Authentication authentication) {
        var patients = patientService.getAllPatients();
        patients.forEach(this::preparePatientImage);

        String currentUsername = authentication != null ? authentication.getName() : null;
        model.addAttribute("patients", patients);
        model.addAttribute("currentUsername", currentUsername);

        return "patient/patients";
    }

    @GetMapping("/ordered")
    public String showPatientsOrdered(Model model, Authentication authentication) {
        List<Patient> patients = patientService.getAllPatientsOrdered();
        patients.forEach(this::preparePatientImage);

        String currentUsername = authentication != null ? authentication.getName() : null;
        model.addAttribute("patients", patients);
        model.addAttribute("currentUsername", currentUsername);

        return "patient/patients";
    }

    @GetMapping("/search")
    public String searchPatients(@RequestParam String name, Model model, Authentication authentication) {
        List<Patient> patients = patientService.getPatientsByLastName(name);
        patients.forEach(this::preparePatientImage);

        String currentUsername = authentication != null ? authentication.getName() : null;
        model.addAttribute("patients", patients);
        model.addAttribute("currentUsername", currentUsername);

        return "patient/patients";
    }

    @GetMapping("/add")
    public String showAddPatientForm(Model model) {
        model.addAttribute("patientVM", new PatientViewModel());
        model.addAttribute("bloodTypes", BloodType.values());
        model.addAttribute("doctors", allDoctors);
        return "patient/add-patient";
    }

    @PostMapping("/add")
    public String addPatientSubmit(@Valid @ModelAttribute("patientVM") PatientViewModel patientVM,
                                   @RequestParam(value = "familyDoctorId", required = false) Integer familyDoctorId,
                                   BindingResult bindingResult,
                                   Model model,
                                   @AuthenticationPrincipal UserDetails principal) throws IOException {
        if (bindingResult.hasErrors()) {
            model.addAttribute("bloodTypes", BloodType.values());
            model.addAttribute("doctors", allDoctors);
            return "patient/add-patient";
        }

        if (patientVM.getImageFile() != null && !patientVM.getImageFile().isEmpty()) {
            String originalFilename = Path.of(patientVM.getImageFile().getOriginalFilename())
                    .getFileName()
                    .toString();

            String safeFilename = System.currentTimeMillis() + "_" +
                    originalFilename.replaceAll("[^a-zA-Z0-9.-]", "_");

            Path targetPath = Paths.get(UPLOAD_DIR, safeFilename);
            Files.copy(patientVM.getImageFile().getInputStream(), targetPath);
            patientVM.setImageUrl("/uploads/" + safeFilename);
        }

        Patient patient = patientVM.toPatient();

        if (principal != null) {
            userAccountRepository.findByUsername(principal.getUsername())
                    .ifPresent(patient::setOwner);
        }

        Doctor familyDoctor = null;
        if (familyDoctorId != null) {
            familyDoctor = doctorServiceJpa.getDoctorById(familyDoctorId);
            patient.setFamilyDoctor(familyDoctor);
        }

        patientService.addPatient(patient);

        if (familyDoctor != null) {
            Consultation initialConsult = new Consultation();
            initialConsult.setPatient(patient);
            initialConsult.setDoctor(familyDoctor);
            initialConsult.setConsultationDate(LocalDateTime.now().plusDays(3));
            consultationService.addConsultation(initialConsult);
        }

        return "redirect:/patient";
    }

    @GetMapping("/{id}")
    public String showPatientDetails(@PathVariable Integer id, Model model, Authentication authentication) {
        Patient patient = patientService.getPatientWithRelations(id);
        preparePatientImage(patient);

        boolean isAdmin = authentication != null &&
                authentication.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        boolean isOwner = patient.getOwner() != null &&
                authentication != null &&
                patient.getOwner().getUsername().equals(authentication.getName());

        model.addAttribute("patient", patient);
        model.addAttribute("doctors", patient.getDoctors());
        model.addAttribute("appointments", appointmentService.getAppointmentsByPatientId(id));
        model.addAttribute("canEdit", isAdmin || isOwner);

        return "patient/details-patient";
    }

    @PostMapping("/{id}/delete")
    public String deletePatient(@PathVariable("id") int id,
                                @AuthenticationPrincipal UserDetails principal) {
        Patient patient = patientService.getPatientWithOwner(id);
        if (patient == null) return "redirect:/patient";

        boolean isAdmin = principal != null &&
                principal.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        boolean isOwner = principal != null &&
                patient.getOwner() != null &&
                patient.getOwner().getUsername().equals(principal.getUsername());

        if (!isAdmin && !isOwner) return "redirect:/patient?error=forbidden";

        patientService.deletePatient(id);
        return "redirect:/patient";
    }

    @GetMapping("/{id}/edit")
    public String showEditPatientForm(@PathVariable Integer id,
                                      Model model,
                                      @AuthenticationPrincipal UserDetails principal) {
        Patient patient = patientService.getPatientWithOwner(id);
        if (patient == null) return "redirect:/patient";

        boolean isAdmin = principal != null &&
                principal.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        boolean isOwner = principal != null &&
                patient.getOwner() != null &&
                patient.getOwner().getUsername().equals(principal.getUsername());

        if (!isAdmin && !isOwner) return "redirect:/patient?error=forbidden";

        PatientEditViewModel editVM = new PatientEditViewModel();
        editVM.setName(patient.getName());
        editVM.setAge(patient.getAge());
        editVM.setBloodType(patient.getBloodType());
        editVM.setInsured(patient.isInsured());
        editVM.setInsuranceNumber(patient.getInsuranceNumber());
        editVM.setImageUrl(patient.getImageUrl());

        Integer currentFamilyDoctorId = patient.getFamilyDoctor() != null
                ? patient.getFamilyDoctor().getId()
                : null;

        model.addAttribute("patientVM", editVM);
        model.addAttribute("patientId", id);
        model.addAttribute("bloodTypes", BloodType.values());
        model.addAttribute("doctors", allDoctors);
        model.addAttribute("currentFamilyDoctorId", currentFamilyDoctorId);

        return "patient/edit-patient";
    }

    @PostMapping("/{id}/edit")
    public String editPatientSubmit(@PathVariable Integer id,
                                    @Valid @ModelAttribute("patientVM") PatientEditViewModel patientVM,
                                    @RequestParam(value = "familyDoctorId", required = false) Integer familyDoctorId,
                                    BindingResult bindingResult,
                                    Model model,
                                    @AuthenticationPrincipal UserDetails principal) throws IOException {
        if (bindingResult.hasErrors()) {
            model.addAttribute("patientId", id);
            model.addAttribute("bloodTypes", BloodType.values());
            model.addAttribute("doctors", allDoctors);
            return "patient/edit-patient";
        }

        Patient existing = patientService.getPatientWithOwner(id);
        if (existing == null) return "redirect:/patient";

        boolean isAdmin = principal != null &&
                principal.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        boolean isOwner = principal != null &&
                existing.getOwner() != null &&
                existing.getOwner().getUsername().equals(principal.getUsername());

        if (!isAdmin && !isOwner) return "redirect:/patient?error=forbidden";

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
                    .getFileName()
                    .toString();

            String safeFilename = System.currentTimeMillis() + "_" +
                    originalFilename.replaceAll("[^a-zA-Z0-9.-]", "_");

            Path targetPath = Paths.get(UPLOAD_DIR, safeFilename);
            Files.copy(patientVM.getImageFile().getInputStream(), targetPath);
            existing.setImageUrl("/uploads/" + safeFilename);
        }

        patientService.updatePatient(existing);
        return "redirect:/patient/" + id;
    }

    private void preparePatientImage(Patient patient) {
        String imageUrl = patient.getImageUrl();

        if (imageUrl == null || imageUrl.isBlank()) {
            patient.setImageUrl(null);
            return;
        }

        imageUrl = imageUrl.trim();

        if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://") || imageUrl.startsWith("//")) {
            patient.setImageUrl(imageUrl);
            return;
        }

        if (imageUrl.startsWith("/images/")) {
            patient.setImageUrl(imageUrl);
            return;
        }

        if (!imageUrl.startsWith("/uploads/")) {
            if (imageUrl.startsWith("uploads/")) {
                imageUrl = "/" + imageUrl;
            } else {
                imageUrl = "/uploads/" + imageUrl;
            }
        }

        Path filePath = Paths.get(System.getProperty("user.dir") + imageUrl);
        if (Files.exists(filePath)) {
            patient.setImageUrl(imageUrl);
        } else {
            patient.setImageUrl(null);
        }
    }
}