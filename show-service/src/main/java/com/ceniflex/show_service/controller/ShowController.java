package com.ceniflex.show_service.controller;

import com.ceniflex.show_service.model.*;
import com.ceniflex.show_service.repository.*;
import lombok.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/shows")
public class ShowController {

    private final ShowRepository showRepository;
    private final TheaterRepository theaterRepository;
    private final TheaterDisplayRepository theaterDisplayRepository;
    private final MovieRepository movieRepository;
    private final ScreenRepository screenRepository;
    private final ShowtimeRepository showtimeRepository;
    private final ShowSeatRepository showSeatRepository;

    public ShowController(
            ShowRepository showRepository,
            TheaterRepository theaterRepository,
            TheaterDisplayRepository theaterDisplayRepository,
            MovieRepository movieRepository,
            ScreenRepository screenRepository,
            ShowtimeRepository showtimeRepository,
            ShowSeatRepository showSeatRepository) {
        this.showRepository = showRepository;
        this.theaterRepository = theaterRepository;
        this.theaterDisplayRepository = theaterDisplayRepository;
        this.movieRepository = movieRepository;
        this.screenRepository = screenRepository;
        this.showtimeRepository = showtimeRepository;
        this.showSeatRepository = showSeatRepository;
    }

    @GetMapping
    public ResponseEntity<?> getShowsByTheater(@RequestParam Long theaterId) {
        System.out.println(">>> [show-service] Inside getShowsByTheater. Querying shows for theaterId=" + theaterId);
        List<Show> shows = showRepository.findByTheaterIdOrderByShowDateAscShowTimeAsc(theaterId);
        System.out.println(">>> [show-service] getShowsByTheater SUCCESS. Total shows found: " + shows.size());
        for (Show s : shows) {
            System.out.println("  - Show ID: " + s.getId() + " | Movie: " + s.getMovieName() + " | Theater ID: " + (s.getTheater() != null ? s.getTheater().getId() : "null"));
        }
        return ResponseEntity.ok(shows);
    }

    @PostMapping("/add")
    @Transactional
    public ResponseEntity<?> addShow(@RequestBody AddShowRequest request) {
        System.out.println(">>> [show-service] Inside addShow. Request theaterId=" + request.getTheaterId() + ", movieName=" + request.getMovieName());
        try {
            Theater theater = theaterRepository.findById(request.getTheaterId())
                    .orElseThrow(() -> new IllegalArgumentException("Associated theater not found!"));

            Integer seats = theater.getNumberOfSeats();
            if (seats == null || seats <= 0) {
                seats = 120; // default backup capacity
            }

            // 1. Save to the main admin displays 'shows' table
            Show show = Show.builder()
                    .movieName(request.getMovieName())
                    .screenName(request.getScreenName())
                    .showDate(request.getShowDate())
                    .showTime(request.getShowTime())
                    .ticketPrice(request.getTicketPrice())
                    .posterUrl(request.getPosterUrl())
                    .availableSeats(seats)
                    .pincode(theater.getPincode())
                    .theaterCode(String.valueOf(theater.getId()))
                    .location(theater.getLocation())
                    .theater(theater)
                    .build();

            Show savedShow = showRepository.save(show);

            // 2. Synchronize to the user application database structure:
            
            // A. Ensure theater display entry exists (theater table)
            TheaterDisplay theaterDisplayObj = theaterDisplayRepository.findById(theater.getId()).orElse(null);
            if (theaterDisplayObj == null) {
                theaterDisplayObj = TheaterDisplay.builder()
                        .id(theater.getId())
                        .name(theater.getName())
                        .city(theater.getLocation())
                        .address(theater.getLocation())
                        .pincode(theater.getPincode())
                        .build();
                theaterDisplayRepository.save(theaterDisplayObj);
            } else {
                theaterDisplayObj.setPincode(theater.getPincode());
                theaterDisplayRepository.save(theaterDisplayObj);
            }

            // B. Ensure movie display entry exists (movies table)
            Movie movie = movieRepository.findByTitle(request.getMovieName()).orElse(null);
            if (movie == null) {
                movie = Movie.builder()
                        .title(request.getMovieName())
                        .posterUrl(request.getPosterUrl())
                        .genre("Action / Drama") // generic fallback
                        .language("English")
                        .durationInMinutes(120)
                        .description("Enjoy this beautiful presentation at Ceniflex.")
                        .releaseDate(LocalDate.now())
                        .build();
                movieRepository.save(movie);
            } else {
                // Update posterUrl if a new one is provided
                if (request.getPosterUrl() != null && !request.getPosterUrl().isBlank()) {
                    movie.setPosterUrl(request.getPosterUrl());
                    movieRepository.save(movie);
                }
            }

            // C. Ensure screen display entry exists (screen table)
            Screen screen = screenRepository.findByNameAndTheaterId(request.getScreenName(), theater.getId()).orElse(null);
            if (screen == null) {
                screen = Screen.builder()
                        .name(request.getScreenName())
                        .theaterId(theater.getId())
                        .build();
                screenRepository.save(screen);
            }

            // D. Create the user app showtime entry (showtime table)
            Showtime showtime = Showtime.builder()
                    .showDate(request.getShowDate())
                    .startTime(request.getShowTime())
                    .movie(movie)
                    .screen(screen)
                    .build();
            Showtime savedShowtime = showtimeRepository.save(showtime);

            // E. Populate the user app show seats (show_seat table)
            int rows = 10;
            int seatsPerRow = Math.max(1, seats / rows);
            for (int r = 0; r < rows; r++) {
                char rowChar = (char) ('A' + r);
                for (int s = 1; s <= seatsPerRow; s++) {
                    String seatNum = "" + rowChar + s;
                    ShowSeat seat = ShowSeat.builder()
                            .seatNumber(seatNum)
                            .price(BigDecimal.valueOf(request.getTicketPrice()))
                            .isBooked(false)
                            .showtimeId(savedShowtime.getId())
                            .build();
                    showSeatRepository.save(seat);
                }
            }

            System.out.println(">>> [show-service] addShow SUCCESS: Saved show with ID=" + savedShow.getId() + ", movieName=" + savedShow.getMovieName());
            return ResponseEntity.status(HttpStatus.CREATED).body(savedShow);
        } catch (Exception e) {
            System.out.println(">>> [show-service] addShow ERROR: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error adding showtime: " + e.getMessage()));
        }
    }

    @PostMapping("/delete/{id}")
    @Transactional
    public ResponseEntity<?> deleteShow(@PathVariable Long id, @RequestParam Long theaterId) {
        try {
            Show show = showRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Show not found!"));

            // Multi-tenant boundary check: make sure the show belongs to the requested theater
            if (!show.getTheater().getId().equals(theaterId)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Unauthorized deletion attempt!"));
            }

            // 1. Delete from admin displays 'shows' table
            showRepository.delete(show);

            // 2. Synchronize deletion by finding matching user app showtime(s)
            List<Showtime> showtimes = showtimeRepository.findAll();
            for (Showtime st : showtimes) {
                if (st.getShowDate().equals(show.getShowDate())
                        && st.getStartTime().equals(show.getShowTime())
                        && st.getMovie().getTitle().equalsIgnoreCase(show.getMovieName())
                        && st.getScreen().getName().equalsIgnoreCase(show.getScreenName())
                        && st.getScreen().getTheaterId().equals(theaterId)) {

                    // A. Delete associated seats (show_seat table)
                    showSeatRepository.deleteByShowtimeId(st.getId());

                    // B. Delete the showtime (showtime table)
                    showtimeRepository.delete(st);
                }
            }

            return ResponseEntity.ok(Map.of("success", true, "message", "Showtime deleted successfully!"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error deleting showtime: " + e.getMessage()));
        }
    }

    // Inner DTO class for request payload
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AddShowRequest {
        private Long theaterId;
        private String movieName;
        private String screenName;
        private LocalDate showDate;
        private LocalTime showTime;
        private Double ticketPrice;
        private String posterUrl;
    }
}
