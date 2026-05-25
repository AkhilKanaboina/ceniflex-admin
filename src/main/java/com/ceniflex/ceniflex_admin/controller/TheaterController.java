package com.ceniflex.ceniflex_admin.controller;

import com.ceniflex.ceniflex_admin.model.Theater;
import com.ceniflex.ceniflex_admin.security.TheaterUserDetails;
import org.springframework.beans.factory.annotation.Value;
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

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class TheaterController {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${service.theater.url}")
    private String theaterServiceBaseUrl;

    @GetMapping("/theaters")
    public String viewTheaters(@AuthenticationPrincipal TheaterUserDetails userDetails, Model model) {
        if (userDetails != null) {
            model.addAttribute("theaterName", userDetails.getTheaterName());
            model.addAttribute("theaterEmail", userDetails.getUsername());
            model.addAttribute("theaterId", userDetails.getTheaterId());
        } else {
            model.addAttribute("theaterName", "Ceniflex Partner");
        }

        try {
            String url = theaterServiceBaseUrl + "/api/theaters";
            Theater[] theatersArray = restTemplate.getForObject(url, Theater[].class);
            List<Theater> theaters = Arrays.asList(theatersArray != null ? theatersArray : new Theater[0]);
            model.addAttribute("theaters", theaters);
        } catch (Exception e) {
            model.addAttribute("error", "Error loading theater partners: " + e.getMessage());
        }

        return "theaters";
    }

    @PostMapping("/theaters/add")
    public String addTheater(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String location,
            @RequestParam String pincode,
            @RequestParam String contactNumber,
            @RequestParam Integer numberOfSeats,
            RedirectAttributes redirectAttributes) {

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("name", name);
            requestBody.put("email", email);
            requestBody.put("password", password);
            requestBody.put("location", location);
            requestBody.put("pincode", pincode);
            requestBody.put("contactNumber", contactNumber);
            requestBody.put("numberOfSeats", numberOfSeats);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            String url = theaterServiceBaseUrl + "/api/theaters/add";
            restTemplate.postForEntity(url, request, Object.class);

            redirectAttributes.addFlashAttribute("success", "Theater '" + name + "' added successfully via theater-service!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error creating theater: " + e.getMessage());
        }

        return "redirect:/theaters";
    }

    @PostMapping("/theaters/delete/{id}")
    public String deleteTheater(
            @PathVariable Long id,
            @AuthenticationPrincipal TheaterUserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        if (userDetails != null && userDetails.getTheaterId().equals(id)) {
            redirectAttributes.addFlashAttribute("error", "You cannot delete your own logged-in account!");
            return "redirect:/theaters";
        }

        try {
            String url = theaterServiceBaseUrl + "/api/theaters/delete/" + id;
            restTemplate.postForEntity(url, null, Object.class);
            redirectAttributes.addFlashAttribute("success", "Theater deleted successfully via theater-service!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting theater: " + e.getMessage());
        }

        return "redirect:/theaters";
    }
}
