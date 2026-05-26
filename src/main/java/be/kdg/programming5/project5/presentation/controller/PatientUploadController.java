package be.kdg.programming5.project5.presentation.controller;

import be.kdg.programming5.project5.service.PatientCsvService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;

@Controller
@RequestMapping("/patient")
public class PatientUploadController {

    private final PatientCsvService patientCsvService;

    public PatientUploadController(PatientCsvService patientCsvService) {
        this.patientCsvService = patientCsvService;
    }

    @GetMapping("/upload")
    public ModelAndView showUploadPage() {
        ModelAndView mav = new ModelAndView("patient/upload-patient-csv");
        mav.addObject("inProgress", false);
        return mav;
    }

    @PostMapping("/upload")
    public ModelAndView uploadCsv(@RequestParam("patientsCsv") MultipartFile file) throws IOException {
        patientCsvService.handlePatientsCsv(file.getInputStream());

        ModelAndView mav = new ModelAndView("patient/upload-patient-csv");
        mav.addObject("inProgress", true);
        mav.addObject("message", "CSV upload started. Patients are being created in the background.");
        return mav;
    }
}