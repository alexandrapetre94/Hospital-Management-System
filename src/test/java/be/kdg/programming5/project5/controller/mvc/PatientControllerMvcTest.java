package be.kdg.programming5.project5.controller.mvc;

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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class PatientControllerMvcTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private UserAccountRepository userAccountRepository;

    private Patient patient1;
    private Patient patient2;

@BeforeEach
void setUp() {
    patientRepository.deleteAll();
    userAccountRepository.deleteAll();

    patient1 = new Patient("Janice Litman", 30, BloodType.A, null, false);
    patientRepository.save(patient1);

    patient2 = new Patient("Richard Burke", 46, BloodType.A, null, true);
    patient2.setInsuranceNumber("INS-001-001-001");
    patientRepository.save(patient2);
}

@Test
    void shouldReturnPatientsViewAndFilteredPatientsWhenSearchingByName() throws Exception {
        // Arrange

        // Act
        mockMvc.perform(get("/patient/search")
                        .param("name", "Litman"))
                .andDo(print())
                // Assert
                .andExpect(status().isOk())
                .andExpect(view().name("patient/patients"))
                .andExpect(model().attributeExists("patients"))
                .andExpect(model().attribute("patients", hasSize(1)));
    }

@Test
    void shouldReturnDetailsViewAndPatientWhenPatientExists() throws Exception {
        // Arrange

        // Act
        mockMvc.perform(get("/patient/{id}", patient1.getId())
                        .with(user("alexandra").roles("USER")))
                .andDo(print())
                // Assert
                .andExpect(status().isOk())
                .andExpect(view().name("patient/details-patient"))
                .andExpect(model().attributeExists("patient"))
                .andExpect(model().attributeExists("doctors"))
                .andExpect(model().attributeExists("appointments"))
                .andExpect(model().attributeExists("canEdit"))
                .andExpect(model().attribute("canEdit", is(false)));
    }

@AfterEach
    void cleanUp(){
    patientRepository.deleteAll();
    userAccountRepository.deleteAll();
}

}
