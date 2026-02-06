package be.kdg.programming5.project5.presentation.controller;

import be.kdg.programming5.project5.domain.Doctor;
import be.kdg.programming5.project5.domain.Specialization;
import be.kdg.programming5.project5.presentation.viewmodel.DoctorViewModel;
import be.kdg.programming5.project5.service.interfaces.DoctorServiceInterface;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Slf4j
@Controller
@RequestMapping("/doctor")
public class DoctorController {
    private final DoctorServiceInterface doctorService;
    private final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads";

    public DoctorController(DoctorServiceInterface doctorService) {
        this.doctorService = doctorService;

        File uploadFolder = new File(UPLOAD_DIR);
        if (!uploadFolder.exists()) {
            boolean created = uploadFolder.mkdirs();
            if (created) log.info("Created upload folder at {}", UPLOAD_DIR);
            else log.warn("Failed to create upload folder at {}", UPLOAD_DIR);
        }
    }

    @GetMapping
    public String showDoctors(Model model) {
        List<Doctor> doctors = doctorService.getAllDoctors();

        for (Doctor d : doctors) {
            if (d.getImageUrl() != null && !d.getImageUrl().startsWith("/uploads/")) {
                d.setImageUrl("/uploads/" + d.getImageUrl());
            }
            if (d.getImageUrl() != null) {
                Path filePath = Paths.get(System.getProperty("user.dir") + d.getImageUrl());
                if (!Files.exists(filePath)) d.setImageUrl(null);
            }
        }

        model.addAttribute("doctors", doctors);
        return "doctors";
    }

    @GetMapping("/add")
    public String showAddDoctorForm(Model model) {
        model.addAttribute("doctorVM", new DoctorViewModel());
        model.addAttribute("specializations", Specialization.values());
        return "add-doctor";
    }

    @PostMapping("/add")
    public String addDoctorSubmit(
            @Valid @ModelAttribute("doctorVM") DoctorViewModel doctorVM,
            BindingResult bindingResult,
            Model model
    ) throws IOException {

        if (bindingResult.hasErrors()) {
            model.addAttribute("specializations", Specialization.values());
            return "add-doctor";
        }

        if (doctorVM.getImageFile() != null && !doctorVM.getImageFile().isEmpty()) {
            String originalFilename = Path.of(doctorVM.getImageFile().getOriginalFilename())
                    .getFileName().toString();
            String safeFilename = System.currentTimeMillis() + "_" +
                    originalFilename.replaceAll("[^a-zA-Z0-9\\.\\-]", "_");

            Path targetPath = Paths.get(UPLOAD_DIR, safeFilename);
            Files.copy(doctorVM.getImageFile().getInputStream(), targetPath);

            doctorVM.setImageUrl("/uploads/" + safeFilename);
        }

        doctorService.addDoctor(doctorVM.toDoctor());

        return "redirect:/doctor";
    }

    @GetMapping("/{id}")
    public String showDoctorDetails(@PathVariable("id") int id, Model model) {
        Doctor doctor = doctorService.getDoctorWithRelations(id);
        if (doctor == null) return "redirect:/doctor";

        if (doctor.getImageUrl() != null && !doctor.getImageUrl().startsWith("/uploads/")) {
            doctor.setImageUrl("/uploads/" + doctor.getImageUrl());
        }
        if (doctor.getImageUrl() != null) {
            Path filePath = Paths.get(System.getProperty("user.dir") + doctor.getImageUrl());
            if (!Files.exists(filePath)) {
                doctor.setImageUrl(null);
            }
        }

        model.addAttribute("doctor", doctor);
        model.addAttribute("patients", doctor.getPatients());
        model.addAttribute("appointments", doctorService.getAppointmentsForDoctor(id));

        return "details-doctor";
    }

    @PostMapping("/{id}/delete")
    public String deleteDoctor(@PathVariable("id") int id) {
        doctorService.deleteDoctor(id);
        return "redirect:/doctor";
    }
}
