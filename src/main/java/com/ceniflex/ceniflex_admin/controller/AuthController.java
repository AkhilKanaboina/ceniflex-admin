package com.ceniflex.ceniflex_admin.controller;

import com.ceniflex.ceniflex_admin.model.Show;
import com.ceniflex.ceniflex_admin.repository.ShowRepository;
import com.ceniflex.ceniflex_admin.security.TheaterUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class AuthController {

    private final ShowRepository showRepository;

    public AuthController(ShowRepository showRepository) {
        this.showRepository = showRepository;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal TheaterUserDetails userDetails, Model model) {
        if (userDetails != null) {
            model.addAttribute("theaterName", userDetails.getTheaterName());
            model.addAttribute("theaterEmail", userDetails.getUsername());
            model.addAttribute("theaterId", userDetails.getTheaterId());

            List<Show> shows = showRepository.findByTheaterIdOrderByShowDateAscShowTimeAsc(userDetails.getTheaterId());
            model.addAttribute("shows", shows);
            model.addAttribute("totalShows", shows.size());
        } else {
            model.addAttribute("theaterName", "Ceniflex Partner");
            model.addAttribute("totalShows", 0);
        }
        return "dashboard";
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }
}
