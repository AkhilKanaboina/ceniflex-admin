package com.ceniflex.ceniflex_admin.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "theaters")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Theater {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    private String location;

    private String pincode;

    private String contactNumber;

    private Integer numberOfSeats;

    @Column(nullable = false)
    private String role; // e.g. "ROLE_THEATER"
}
