package com.ceniflex.ceniflex_admin.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "show_seat")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShowSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "is_booked", nullable = false)
    private Boolean isBooked;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(name = "seat_number", nullable = false)
    private String seatNumber;

    @Column(name = "showtime_id", nullable = false)
    private Long showtimeId;
}
