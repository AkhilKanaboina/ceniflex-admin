package com.ceniflex.theater_service.controller;

import com.ceniflex.theater_service.model.Theater;
import com.ceniflex.theater_service.repository.TheaterRepository;
import lombok.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/theaters")
public class TheaterController {

    private final TheaterRepository theaterRepository;
    private final PasswordEncoder passwordEncoder;

    public TheaterController(TheaterRepository theaterRepository, PasswordEncoder passwordEncoder) {
        this.theaterRepository = theaterRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public ResponseEntity<?> getAllTheaters() {
        List<Theater> theaters = theaterRepository.findAll();
        System.out.println(">>> [theater-service] Inside getAllTheaters. Total theaters found: " + theaters.size());
        for (Theater t : theaters) {
            System.out.println("  - ID: " + t.getId() + " | Name: " + t.getName() + " | Email: " + t.getEmail());
        }
        return ResponseEntity.ok(theaters);
    }

    @PostMapping("/add")
    public ResponseEntity<?> addTheater(@RequestBody AddTheaterRequest request) {
        System.out.println(">>> [theater-service] Inside addTheater. Saving theater: name=" + request.getName() + ", email=" + request.getEmail());
        
        if (theaterRepository.findByEmail(request.getEmail()).isPresent()) {
            System.out.println(">>> [theater-service] addTheater FAILED: Email already exists: " + request.getEmail());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "A theater with email '" + request.getEmail() + "' already exists!"));
        }

        try {
            Theater theater = Theater.builder()
                    .name(request.getName())
                    .email(request.getEmail())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .location(request.getLocation())
                    .pincode(request.getPincode())
                    .contactNumber(request.getContactNumber())
                    .numberOfSeats(request.getNumberOfSeats())
                    .role("ROLE_THEATER")
                    .build();

            Theater savedTheater = theaterRepository.save(theater);
            System.out.println(">>> [theater-service] addTheater SUCCESS: Saved theater with ID=" + savedTheater.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(savedTheater);
        } catch (Exception e) {
            System.out.println(">>> [theater-service] addTheater ERROR: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error creating theater: " + e.getMessage()));
        }
    }

    @PostMapping("/delete/{id}")
    public ResponseEntity<?> deleteTheater(@PathVariable Long id) {
        try {
            if (theaterRepository.existsById(id)) {
                theaterRepository.deleteById(id);
                return ResponseEntity.ok(Map.of("success", true, "message", "Theater deleted successfully!"));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Theater not found!"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error deleting theater: " + e.getMessage()));
        }
    }

    // Inner DTO class for clean JSON request parsing
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AddTheaterRequest {
        private String name;
        private String email;
        private String password;
        private String location;
        private String pincode;
        private String contactNumber;
        private Integer numberOfSeats;
    }
}
