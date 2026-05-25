package com.ceniflex.ceniflex_admin.controller;

import com.ceniflex.ceniflex_admin.model.Theater;
import com.ceniflex.ceniflex_admin.model.TheaterDisplay;
import com.ceniflex.ceniflex_admin.repository.TheaterDisplayRepository;
import com.ceniflex.ceniflex_admin.repository.TheaterRepository;
import com.ceniflex.ceniflex_admin.security.TheaterUserDetails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
public class SettingsController {

    private final TheaterRepository theaterRepository;
    private final TheaterDisplayRepository theaterDisplayRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${service.auth.url}")
    private String authServiceBaseUrl;

    public SettingsController(TheaterRepository theaterRepository, TheaterDisplayRepository theaterDisplayRepository) {
        this.theaterRepository = theaterRepository;
        this.theaterDisplayRepository = theaterDisplayRepository;
    }

    @GetMapping("/settings")
    public String viewSettings(@AuthenticationPrincipal TheaterUserDetails userDetails, Model model) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        Theater theater = theaterRepository.findById(userDetails.getTheaterId())
                .orElseThrow(() -> new IllegalArgumentException("Logged-in theater not found"));

        model.addAttribute("theaterName", theater.getName());
        model.addAttribute("theaterEmail", theater.getEmail());
        model.addAttribute("theaterId", theater.getId());
        model.addAttribute("theater", theater);

        return "settings";
    }

    @PostMapping("/settings/update")
    @Transactional
    public String updateSettings(
            @AuthenticationPrincipal TheaterUserDetails userDetails,
            @RequestParam String name,
            @RequestParam String location,
            @RequestParam String pincode,
            @RequestParam String contactNumber,
            @RequestParam Integer numberOfSeats,
            RedirectAttributes redirectAttributes) {

        if (userDetails == null) {
            return "redirect:/login";
        }

        try {
            // 1. Delegate update to auth-service via REST
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("id", userDetails.getTheaterId());
            requestBody.put("name", name);
            requestBody.put("location", location);
            requestBody.put("pincode", pincode);
            requestBody.put("contactNumber", contactNumber);
            requestBody.put("numberOfSeats", numberOfSeats);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            String url = authServiceBaseUrl + "/api/auth/update";
            restTemplate.postForEntity(url, request, Object.class);

            // 2. Synchronize to user application theater display record
            TheaterDisplay theaterDisplay = theaterDisplayRepository.findById(userDetails.getTheaterId()).orElse(null);
            if (theaterDisplay == null) {
                theaterDisplay = TheaterDisplay.builder()
                        .id(userDetails.getTheaterId())
                        .name(name)
                        .city(location)
                        .address(location)
                        .pincode(pincode)
                        .build();
            } else {
                theaterDisplay.setName(name);
                theaterDisplay.setCity(location);
                theaterDisplay.setAddress(location);
                theaterDisplay.setPincode(pincode);
            }
            theaterDisplayRepository.save(theaterDisplay);

            redirectAttributes.addFlashAttribute("success", "Theater settings updated successfully via auth-service!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating settings: " + e.getMessage());
        }

        return "redirect:/settings";
    }
}
