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
                        .ignoringRequestMatchers("/api/patient")
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/home", "/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()
                        .requestMatchers("/login", "/logout").permitAll()
                        .requestMatchers(HttpMethod.GET, "/patient", "/patient/ordered", "/patient/search").permitAll()
                        .requestMatchers(HttpMethod.GET, "/patient/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/doctor/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/appointment/**").permitAll()
                        .requestMatchers("/patient/upload").hasRole("ADMIN")
                        .requestMatchers("/doctor/add", "/doctor/*/edit").hasRole("ADMIN")
                        .requestMatchers("/appointment/add").authenticated()
                        .requestMatchers("/patient/add").authenticated()
                        .requestMatchers("/patient/*/edit", "/patient/*/delete").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/patient/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/patient").permitAll()
                        .requestMatchers(HttpMethod.PATCH, "/api/patient/**").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/patient/**").authenticated()
                        .anyRequest().permitAll()
                )
                .formLogin(login -> login
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/patient", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/")
                        .permitAll()
                );

        return http.build();
    }
}