package be.kdg.programming5.project5.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/api/**")
                )
                .authorizeHttpRequests(auth -> auth
                        // Public landing page + static
                        .requestMatchers("/", "/home", "/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()
                        // Auth pages
                        .requestMatchers("/login", "/logout").permitAll()

                        // Public read-only access for hospital data (as you already had)
                        .requestMatchers(HttpMethod.GET, "/patient", "/patient/ordered", "/patient/search").permitAll()
                        .requestMatchers(HttpMethod.GET, "/patient/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/doctor/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/appointment/**").permitAll()

                        // Protected write operations
                        .requestMatchers("/doctor/add", "/doctor/*/edit").hasRole("ADMIN")
                        .requestMatchers("/appointment/add").authenticated()
                        .requestMatchers("/patient/add").authenticated()
                        .requestMatchers("/patient/*/edit", "/patient/*/delete").authenticated()

                        // API
                        .requestMatchers(HttpMethod.GET, "/api/patient/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/patient/**").authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/api/patient/**").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/patient/**").authenticated()

                        .anyRequest().permitAll()
                )
                .formLogin(login -> login
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/patient", true) // after successful login, go to patient list
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/") // after logout, go back to landing page instead of /patient
                        .permitAll()
                );

        return http.build();
    }
}