package be.kdg.programming5.project5.config;

import be.kdg.programming5.project5.domain.UserAccount;
import be.kdg.programming5.project5.repository.jpa.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initUsers(UserAccountRepository userRepo, PasswordEncoder encoder) {
        return args -> {
            if (userRepo.count() == 0) {
                UserAccount user1 = new UserAccount();
                user1.setUsername("alexandra");
                user1.setPasswordHash(encoder.encode("1234"));
                user1.setRole("ROLE_USER");

                UserAccount admin = new UserAccount();
                admin.setUsername("admin");
                admin.setPasswordHash(encoder.encode("admin123"));
                admin.setRole("ROLE_ADMIN");

                userRepo.save(user1);
                userRepo.save(admin);
            }
        };
    }
}
