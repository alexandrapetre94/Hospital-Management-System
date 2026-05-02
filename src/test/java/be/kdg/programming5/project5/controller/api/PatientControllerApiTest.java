package be.kdg.programming5.project5.controller.api;

import be.kdg.programming5.project5.domain.BloodType;
import be.kdg.programming5.project5.domain.Patient;
import be.kdg.programming5.project5.repository.PatientRepository;
import be.kdg.programming5.project5.repository.UserAccountRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class PatientControllerApiTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private UserAccountRepository userAccountRepository;

    private Patient patient;

@BeforeEach
void setUp() {
    patientRepository.deleteAll();
    userAccountRepository.deleteAll();

    patient = new Patient("Janice Litman", 30, BloodType.A, null, false);
    patientRepository.save(patient);
}


@Test
    void ShouldReturnOkAndPatientIfPatientExists() throws Exception {

    // Arrange

    // Act
    mockMvc.perform(get("/api/patient/{id}", patient.getId())
                    .accept(MediaType.APPLICATION_JSON))
            .andDo(print())
            // Assert
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(patient.getId()))
            .andExpect(jsonPath("$.name").value("Janice Litman"))
            .andExpect(jsonPath("$.age").value(30))
            .andExpect(jsonPath("$.bloodType").value("A"))
            .andExpect(jsonPath("$.insured").value(false));
}

@Test
    void ShouldReturnNotFoundIfPatientDoesNotExist() throws Exception {

    // Arrange

    // Act
    mockMvc.perform(get("/api/patient/{id}", 9999)
                    .accept(MediaType.APPLICATION_JSON))
            .andDo(print())
            // Assert
            .andExpect(status().isNotFound());
}

@AfterEach
    void cleanUp(){
    patientRepository.deleteAll();
    userAccountRepository.deleteAll();
}

}
