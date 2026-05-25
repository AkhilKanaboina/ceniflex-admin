package com.ceniflex.ceniflex_admin.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "theater")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TheaterDisplay {

    @Id
    private Long id;

    @Column(nullable = false)
    private String name;

    private String city;

    private String address;

    private String pincode;
}
