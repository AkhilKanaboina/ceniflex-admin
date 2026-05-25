package com.ceniflex.auth_service.config;

import com.ceniflex.auth_service.model.Theater;
import com.ceniflex.auth_service.repository.TheaterRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final TheaterRepository theaterRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(TheaterRepository theaterRepository, PasswordEncoder passwordEncoder) {
        this.theaterRepository = theaterRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (theaterRepository.count() == 0) {
            // Seed default theater admin
            Theater defaultTheater = Theater.builder()
                    .name("Ceniflex Premium Cinema")
                    .email("admin@ceniflex.com")
                    .password(passwordEncoder.encode("admin123"))
                    .location("Downtown Metro")
                    .contactNumber("+1-555-0199")
                    .role("ROLE_THEATER")
                    .build();

            theaterRepository.save(defaultTheater);
            System.out.println("----------------------------------------------------------------");
            System.out.println("Seeded Default Theater Admin account successfully inside auth-service!");
            System.out.println("Email: admin@ceniflex.com");
            System.out.println("Password: admin123");
            System.out.println("----------------------------------------------------------------");
        }
    }
}
