package be.kdg.programming5.project5.service;

import be.kdg.programming5.project5.domain.Patient;
import be.kdg.programming5.project5.repository.PatientRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

@Service
public class PatientCsvService {

    private static final String DEFAULT_IMAGE = "/images/default.png";

    private final PatientRepository patientRepository;

    public PatientCsvService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Async
    public void handlePatientsCsv(InputStream inputStream) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            reader.lines()
                    .skip(1)
                    .filter(line -> !line.isBlank())
                    .forEach(this::savePatientFromCsv);
        } catch (IOException e) {
            throw new RuntimeException("Failed to process CSV file", e);
        }
    }

    private void savePatientFromCsv(String line) {
        String[] parts = line.split(",");

        if (parts.length < 5) {
            return;
        }

        Patient patient = new Patient();
        patient.setName(parts[0].trim());
        patient.setAge(Integer.parseInt(parts[1].trim()));
        patient.setInsured(Boolean.parseBoolean(parts[2].trim()));

        String insuranceNumber = parts[3].trim();
        patient.setInsuranceNumber(insuranceNumber.isBlank() ? null : insuranceNumber);

        String imageUrl = parts[4].trim();
        patient.setImageUrl(normalizeImageUrl(imageUrl));

        patientRepository.save(patient);
    }

    private String normalizeImageUrl(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            return DEFAULT_IMAGE;
        }

        String cleaned = imageUrl.trim();

        if (cleaned.equals("default.png")
                || cleaned.equals("images/default.png")
                || cleaned.equals("imagesdefault.png")) {
            return DEFAULT_IMAGE;
        }

        if (cleaned.startsWith("http://") || cleaned.startsWith("https://") || cleaned.startsWith("/")) {
            return cleaned;
        }

        return DEFAULT_IMAGE;
    }
}