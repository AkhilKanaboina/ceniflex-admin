package com.ceniflex.auth_service.controller;

import com.ceniflex.auth_service.config.JwtTokenProvider;
import com.ceniflex.auth_service.model.Theater;
import com.ceniflex.auth_service.repository.TheaterRepository;
import lombok.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final TheaterRepository theaterRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthController(TheaterRepository theaterRepository, PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
        this.theaterRepository = theaterRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Optional<Theater> theaterOpt = theaterRepository.findByEmail(request.getUsername());

        if (theaterOpt.isEmpty() || !passwordEncoder.matches(request.getPassword(), theaterOpt.get().getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid email or password"));
        }

        Theater theater = theaterOpt.get();
        String token = jwtTokenProvider.generateToken(theater.getId(), theater.getName(), theater.getEmail(), theater.getRole());

        return ResponseEntity.ok(new LoginResponse(
                token,
                theater.getId(),
                theater.getName(),
                theater.getEmail(),
                theater.getRole()
        ));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (theaterRepository.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Email is already registered"));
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
            return ResponseEntity.status(HttpStatus.CREATED).body(savedTheater);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error creating theater: " + e.getMessage()));
        }
    }

    @PostMapping("/update")
    public ResponseEntity<?> update(@RequestBody UpdateRequest request) {
        Optional<Theater> theaterOpt = theaterRepository.findById(request.getId());
        if (theaterOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Theater not found"));
        }

        try {
            Theater theater = theaterOpt.get();
            theater.setName(request.getName());
            theater.setLocation(request.getLocation());
            theater.setPincode(request.getPincode());
            theater.setContactNumber(request.getContactNumber());
            theater.setNumberOfSeats(request.getNumberOfSeats());

            Theater updatedTheater = theaterRepository.save(theater);
            return ResponseEntity.ok(updatedTheater);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error updating theater: " + e.getMessage()));
        }
    }

    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestParam String token) {
        if (jwtTokenProvider.validateToken(token)) {
            var claims = jwtTokenProvider.getClaimsFromToken(token);
            return ResponseEntity.ok(Map.of(
                    "valid", true,
                    "theaterId", claims.get("theaterId"),
                    "email", claims.getSubject(),
                    "name", claims.get("name"),
                    "role", claims.get("role")
            ));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("valid", false, "error", "Invalid or expired token"));
        }
    }

    // Inner DTO classes for clean JSON parsing
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginRequest {
        private String username;
        private String password;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginResponse {
        private String token;
        private Long theaterId;
        private String name;
        private String email;
        private String role;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RegisterRequest {
        private String name;
        private String email;
        private String password;
        private String location;
        private String pincode;
        private String contactNumber;
        private Integer numberOfSeats;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        private Long id;
        private String name;
        private String location;
        private String pincode;
        private String contactNumber;
        private Integer numberOfSeats;
    }
}
