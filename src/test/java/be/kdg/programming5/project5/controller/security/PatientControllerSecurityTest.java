package be.kdg.programming5.project5.controller.security;

import be.kdg.programming5.project5.domain.BloodType;
import be.kdg.programming5.project5.domain.Patient;
import be.kdg.programming5.project5.domain.UserAccount;
import be.kdg.programming5.project5.repository.PatientRepository;
import be.kdg.programming5.project5.repository.UserAccountRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class PatientControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private UserAccount owner;
    private UserAccount other;
    private UserAccount admin;
    private Patient patient;

@BeforeEach
    void setUp() {
        patientRepository.deleteAll();
        userAccountRepository.deleteAll();

        owner = new UserAccount();
        owner.setUsername("owner");
        owner.setPasswordHash(passwordEncoder.encode("owner"));
        owner.setRole("ROLE_USER");
        owner = userAccountRepository.save(owner);

        other = new UserAccount();
        other.setUsername("other");
        other.setPasswordHash(passwordEncoder.encode("other"));
        other.setRole("ROLE_USER");
        other = userAccountRepository.save(other);

        admin = new UserAccount();
        admin.setUsername("admin");
        admin.setPasswordHash(passwordEncoder.encode("admin"));
        admin.setRole("ROLE_ADMIN");
        admin = userAccountRepository.save(admin);

        patient = new Patient("Janice Litman", 30, BloodType.A, null, false);
        patient.setOwner(owner);
        patient = patientRepository.save(patient);
    }

@Test
    void shouldDeletePatientWhenOwned() throws Exception {
        mockMvc.perform(post("/patient/{id}/delete", patient.getId())
                        .with(user("owner").roles("USER"))
                        .with(csrf()))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/patient"));

        assertFalse(patientRepository.findById(patient.getId()).isPresent());
    }

@Test
    void shouldDeletePatientWhenAdmin() throws Exception {
        mockMvc.perform(post("/patient/{id}/delete", patient.getId())
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/patient"));

        assertFalse(patientRepository.findById(patient.getId()).isPresent());
    }

@Test
    void shouldNotDeletePatientWhenOther() throws Exception {
        mockMvc.perform(post("/patient/{id}/delete", patient.getId())
                        .with(user("other").roles("USER"))
                        .with(csrf()))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/patient?error=forbidden"));

        assertTrue(patientRepository.findById(patient.getId()).isPresent());
    }

@Test
    void shouldShowEditFormWhenOwner() throws Exception {
        mockMvc.perform(get("/patient/{id}/edit", patient.getId())
                        .with(user("owner").roles("USER")))
                .andDo(print())
                .andExpect(status().isOk());
    }

@Test
    void shouldShowEditFormWhenAdmin() throws Exception {
        mockMvc.perform(get("/patient/{id}/edit", patient.getId())
                        .with(user("admin").roles("ADMIN")))
                .andDo(print())
                .andExpect(status().isOk());
    }

@Test
    void shouldNotShowEditFormWhenOther() throws Exception {
        mockMvc.perform(get("/patient/{id}/edit", patient.getId())
                        .with(user("other").roles("USER")))
                .andDo(print())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/patient?error=forbidden"));
    }

@AfterEach
    void cleanUp() {
    patientRepository.deleteAll();
    userAccountRepository.deleteAll();
}
}