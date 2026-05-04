package be.kdg.programming5.project5.service;

import be.kdg.programming5.project5.domain.Patient;
import be.kdg.programming5.project5.repository.AppointmentRepository;
import be.kdg.programming5.project5.repository.ConsultationRepository;
import be.kdg.programming5.project5.repository.DoctorRepository;
import be.kdg.programming5.project5.repository.PatientRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class PatientServiceUnitTest {
    @Autowired
    private PatientServiceJpa sut;

    @MockitoBean
    private PatientRepository patientRepository;

    @MockitoBean
    private DoctorRepository doctorRepository;

    @MockitoBean
    private AppointmentRepository appointmentRepository;

    @MockitoBean
    private ConsultationRepository consultationRepository;

@Test
    void shouldReturnPatientWithRelationsIfPatientExists() {
    // Arrange
    Patient patient = new Patient();
    patient.setId(1);
    patient.setDoctors(new ArrayList<>());
    patient.setAppointments(new ArrayList<>());

    given(patientRepository.findByIdWithRelationsAndOwner(1))
                .willReturn(Optional.of(patient));

    // Act
    Patient result = sut.getPatientWithRelations(1);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.getId());
    verify(patientRepository).findByIdWithRelationsAndOwner(1);
}

@Test
    void shouldThrowExceptionIfPatientWithRelationsDoesNotExist() {
    // Arrange
    given(patientRepository.findByIdWithRelationsAndOwner(999))
                .willReturn(Optional.empty());

    // Act

    // Assert
    assertThrows(EntityNotFoundException.class,
            () -> sut.getPatientWithRelations(999));

    verify(patientRepository).findByIdWithRelationsAndOwner(999);
}

@Test
    void shouldDeleteConsultationsAndPatientIfPatientIsDeleted() {
    // Arrange

    // Act
    sut.deletePatient(5);

    // Assert
    verify(consultationRepository).deleteByPatientId(5);
    verify(patientRepository).deleteById(5);
}

@Test
    void shouldResetIdAndSavePatientWhenAddingPatient() {
    // Arrange
    Patient patient = new Patient();
    patient.setId(99);

    // Act
    sut.addPatient(patient);

    // Assert
    ArgumentCaptor<Patient> patientCaptor = ArgumentCaptor.forClass(Patient.class);
    verify(patientRepository).save(patientCaptor.capture());
    assertNull(patientCaptor.getValue().getId());
}

}



