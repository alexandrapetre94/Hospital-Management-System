package be.kdg.programming5.project5.service;

import be.kdg.programming5.project5.domain.BloodType;
import be.kdg.programming5.project5.domain.Consultation;
import be.kdg.programming5.project5.domain.Doctor;
import be.kdg.programming5.project5.domain.Patient;
import be.kdg.programming5.project5.domain.Specialization;
import be.kdg.programming5.project5.repository.ConsultationRepository;
import be.kdg.programming5.project5.repository.DoctorRepository;
import be.kdg.programming5.project5.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class PatientServiceIntegrationTest {

    @Autowired
    private PatientServiceJpa patientServiceJpa;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private ConsultationRepository consultationRepository;

    @BeforeEach
    void setUp() {
        consultationRepository.deleteAll();
        doctorRepository.deleteAll();
        patientRepository.deleteAll();
    }

    @Test
    void deletePatient_shouldAlsoDeleteConsultationsForThatPatient() {

        // Arrange
        Patient patient = new Patient("Delete Me", 40, BloodType.A, null, false);
        patient = patientRepository.save(patient);

        Patient otherPatient = new Patient("Keep Me", 30, BloodType.B, null, false);
        otherPatient = patientRepository.save(otherPatient);

        Doctor doctor = new Doctor();
        doctor.setName("Test Doctor");
        doctor.setSpecialization(Specialization.CARDIOLOGY);
        doctor.setExperience(10);
        doctor.setAvailable(true);
        doctor.setRating(4.5);
        doctor = doctorRepository.save(doctor);

        Consultation c1 = new Consultation(null, doctor, patient, LocalDateTime.now());
        Consultation c2 = new Consultation(null, doctor, patient, LocalDateTime.now().plusDays(1));
        Consultation cOther = new Consultation(null, doctor, otherPatient, LocalDateTime.now());

        consultationRepository.save(c1);
        consultationRepository.save(c2);
        consultationRepository.save(cOther);

        assertThat(consultationRepository.findAll()).hasSize(3);

        // Act
        patientServiceJpa.deletePatient(patient.getId());

        // Assert
        assertThat(patientRepository.findById(patient.getId())).isEmpty();

        assertThat(consultationRepository.findAll())
                .hasSize(1)
                .first()
                .extracting(c -> c.getPatient().getId())
                .isEqualTo(otherPatient.getId());
    }

    @Test
    void getPatientsByLastName_shouldReturnMatches_whenPatientsExist() {

        // Arrange
        Patient p1 = new Patient("Alice Johnson", 30, BloodType.A, null, false);
        Patient p2 = new Patient("Bob Johnstone", 40, BloodType.B, null, false);
        Patient p3 = new Patient("Carol Smith", 50, BloodType.O, null, false);

        patientRepository.save(p1);
        patientRepository.save(p2);
        patientRepository.save(p3);

        // Act
        var result = patientServiceJpa.searchPatientsByLastName("john");

        // Assert
        assertThat(result)
                .extracting(Patient::getName)
                .contains("Alice Johnson", "Bob Johnstone")
                .doesNotContain("Carol Smith");
    }

    @Test
    void getPatientsByLastName_shouldThrow_whenNoPatientsFound() {

        // Arrange
        PatientService wrapper = new PatientService(patientServiceJpa);

        // Act
        // Assert
        assertThatThrownBy(() -> wrapper.getPatientsByLastName("nonexistent"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("No patients found with last name containing");
    }
}