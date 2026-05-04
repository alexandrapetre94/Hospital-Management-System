package be.kdg.programming5.project5.controller.api;


import be.kdg.programming5.project5.domain.Patient;
import be.kdg.programming5.project5.domain.UserAccount;
import be.kdg.programming5.project5.presentation.mapper.PatientMapper;
import be.kdg.programming5.project5.repository.UserAccountRepository;
import be.kdg.programming5.project5.service.PatientService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class PatientControllerUnitTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PatientService patientService;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userAccountRepository.deleteAll();

        UserAccount user = new UserAccount();
        user.setUsername("alexandra");
        user.setPasswordHash(passwordEncoder.encode("1234"));
        user.setRole("ROLE_USER");
        userAccountRepository.save(user);
    }

    @Test
    void deleteShouldRedirectIfNotSignedIn() throws Exception {
        mockMvc.perform(delete("/api/patient/{id}", 999)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());
    }

@Test
    void deleteShouldReturnNoContentIfPatientExists() throws Exception {
    // Arrange
    Patient patient = new Patient();
    patient.setId(999);

    given(patientService.getPatientById(999)).willReturn(patient);

    // Act
    mockMvc.perform(delete("/api/patient/{id}", 999)
            .with(user("alexandra").roles("USER"))
            .with(csrf()))
            // Assert
            .andExpect(status().isNoContent());

    verify(patientService).deletePatient(999);
}

@Test
    void deleteShouldReturnNotFoundIfPatientDoesNotExist() throws Exception {
    // Arrange
    given(patientService.getPatientById(999)).willReturn(null);

    // Act
    mockMvc.perform(delete("/api/patient/{id}", 999)
            .with(user("alexandra").roles("USER"))
            .with(csrf()))
            // Assert
           .andExpect(status().isNotFound());
    }

@AfterEach
    void cleanUp(){
    userAccountRepository.deleteAll();
}

    }
