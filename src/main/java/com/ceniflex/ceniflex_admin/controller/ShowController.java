package com.ceniflex.ceniflex_admin.controller;

import com.ceniflex.ceniflex_admin.model.*;
import com.ceniflex.ceniflex_admin.repository.TheaterRepository;
import com.ceniflex.ceniflex_admin.security.TheaterUserDetails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class ShowController {

    private final TheaterRepository theaterRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${service.show.url}")
    private String showServiceBaseUrl;

    public ShowController(TheaterRepository theaterRepository) {
        this.theaterRepository = theaterRepository;
    }

    @GetMapping("/shows")
    public String viewShows(@AuthenticationPrincipal TheaterUserDetails userDetails, Model model) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        Theater theater = theaterRepository.findById(userDetails.getTheaterId())
                .orElseThrow(() -> new IllegalArgumentException("Logged-in theater not found"));

        model.addAttribute("theaterName", theater.getName());
        model.addAttribute("theaterEmail", theater.getEmail());
        model.addAttribute("theaterId", theater.getId());
        model.addAttribute("theater", theater);

        // Fetch shows from show-service
        try {
            String url = showServiceBaseUrl + "/api/shows?theaterId=" + userDetails.getTheaterId();
            Show[] showsArray = restTemplate.getForObject(url, Show[].class);
            List<Show> shows = Arrays.asList(showsArray != null ? showsArray : new Show[0]);
            model.addAttribute("shows", shows);
        } catch (Exception e) {
            model.addAttribute("error", "Could not load shows: " + e.getMessage());
        }

        return "shows";
    }

    @PostMapping("/shows/add")
    public String addShow(
            @AuthenticationPrincipal TheaterUserDetails userDetails,
            @RequestParam Long theaterIdInput,
            @RequestParam String movieName,
            @RequestParam String screenName,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate showDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime showTime,
            @RequestParam Double ticketPrice,
            @RequestParam String posterUrl,
            RedirectAttributes redirectAttributes) {

        if (userDetails == null) {
            return "redirect:/login";
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("theaterId", theaterIdInput);
            requestBody.put("movieName", movieName);
            requestBody.put("screenName", screenName);
            requestBody.put("showDate", showDate.toString());
            requestBody.put("showTime", showTime.toString());
            requestBody.put("ticketPrice", ticketPrice);
            requestBody.put("posterUrl", posterUrl);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            String url = showServiceBaseUrl + "/api/shows/add";
            restTemplate.postForEntity(url, request, Object.class);

            redirectAttributes.addFlashAttribute("success", "Show successfully added via show-service!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error adding showtime: " + e.getMessage());
        }

        return "redirect:/shows";
    }

    @PostMapping("/shows/delete/{id}")
    public String deleteShow(
            @PathVariable Long id,
            @AuthenticationPrincipal TheaterUserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        if (userDetails == null) {
            return "redirect:/login";
        }

        try {
            String url = showServiceBaseUrl + "/api/shows/delete/" + id + "?theaterId=" + userDetails.getTheaterId();
            restTemplate.postForEntity(url, null, Object.class);
            redirectAttributes.addFlashAttribute("success", "Showtime deleted successfully via show-service!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting showtime: " + e.getMessage());
        }

        return "redirect:/shows";
    }
}
