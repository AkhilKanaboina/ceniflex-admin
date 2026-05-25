package com.ceniflex.ceniflex_admin.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
public class AuthServiceClientProvider implements AuthenticationProvider {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${service.auth.url}")
    private String authServiceBaseUrl;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = authentication.getName();
        String password = authentication.getCredentials().toString();

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> requestBody = Map.of(
                    "username", username,
                    "password", password
            );

            HttpEntity<Map<String, String>> request = new HttpEntity<>(requestBody, headers);
            String url = authServiceBaseUrl + "/api/auth/login";
            ResponseEntity<LoginResponse> responseEntity = restTemplate.postForEntity(url, request, LoginResponse.class);

            if (responseEntity.getStatusCode().is2xxSuccessful() && responseEntity.getBody() != null) {
                LoginResponse body = responseEntity.getBody();
                TheaterUserDetails userDetails = new TheaterUserDetails(
                        body.getTheaterId(),
                        body.getName(),
                        body.getEmail(),
                        body.getRole(),
                        body.getToken()
                );

                return new UsernamePasswordAuthenticationToken(userDetails, password, userDetails.getAuthorities());
            } else {
                throw new BadCredentialsException("Authentication failed");
            }
        } catch (Exception e) {
            throw new BadCredentialsException("Invalid username or password: " + e.getMessage());
        }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }

    @lombok.Getter
    @lombok.Setter
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class LoginResponse {
        private String token;
        private Long theaterId;
        private String name;
        private String email;
        private String role;
    }
}
