package be.kdg.programming5.project5.config;

import be.kdg.programming5.project5.domain.*;
import be.kdg.programming5.project5.repository.PatientRepository;
import be.kdg.programming5.project5.repository.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("dev")
public class DataInitializer {

    @Bean
    CommandLineRunner initUsers(UserAccountRepository userRepo,
                                PatientRepository patientRepo,
                                PasswordEncoder encoder) {
        return args -> {
            if (userRepo.count() == 0) {
                UserAccount user1 = new UserAccount();
                user1.setUsername("alexandra");
                user1.setPasswordHash(encoder.encode("1234"));
                user1.setRole("ROLE_USER");
                userRepo.save(user1);

                UserAccount admin = new UserAccount();
                admin.setUsername("admin");
                admin.setPasswordHash(encoder.encode("admin123"));
                admin.setRole("ROLE_ADMIN");
                userRepo.save(admin);

                Patient p1 = new Patient("John Doe", 35, BloodType.A, null, false);
                p1.setOwner(user1);
                patientRepo.save(p1);

                InsuredPatient p2 = new InsuredPatient("Jane Smith", 28, BloodType.B, null, "INS-001");
                p2.setOwner(user1);
                patientRepo.save(p2);

                Patient p3 = new Patient("Bob Johnson", 52, BloodType.O, null, false);
                p3.setOwner(admin);
                patientRepo.save(p3);
            }
        };
    }
}