package com.ceniflex.ceniflex_admin.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "movies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String posterUrl;

    private String genre;

    private String language;

    private Integer durationInMinutes;

    @Column(length = 1000)
    private String description;

    private LocalDate releaseDate;
}
