package be.kdg.programming5.project5.repository;

import be.kdg.programming5.project5.domain.BloodType;
import be.kdg.programming5.project5.domain.Patient;
import be.kdg.programming5.project5.repository.PatientRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
class PatientRepositoryTest {

    @Autowired
    private PatientRepository sut;

    @Test
    void shouldNotAllowPatientWithNullName() {
        // Arrange
        Patient patient = new Patient(null, 25, BloodType.A, null, false);

        // Act
        Executable action = () -> sut.saveAndFlush(patient);

        // Assert
        assertThrows(DataIntegrityViolationException.class, action);
    }

    @Test
    void findPatientsByLastNameLike_shouldReturnMatchingPatients() {
        // Arrange
        Patient p1 = new Patient("Alice Johnson", 30, BloodType.A, null, false);
        Patient p2 = new Patient("Bob Johnstone", 40, BloodType.B, null, false);
        Patient p3 = new Patient("Carol Smith", 50, BloodType.O, null, false);

        sut.save(p1);
        sut.save(p2);
        sut.save(p3);

        // Act
        var result = sut.findPatientsByLastNameLike("john");

        // Assert
        org.assertj.core.api.Assertions.assertThat(result)
                .extracting(Patient::getName)
                .contains("Alice Johnson", "Bob Johnstone")
                .doesNotContain("Carol Smith");
    }

    @AfterEach
    void cleanUp() {
        sut.deleteAll();
    }
}