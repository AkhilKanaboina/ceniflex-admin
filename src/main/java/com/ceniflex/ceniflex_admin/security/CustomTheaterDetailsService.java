package com.ceniflex.ceniflex_admin.security;

import com.ceniflex.ceniflex_admin.model.Theater;
import com.ceniflex.ceniflex_admin.repository.TheaterRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

//@Service
public class CustomTheaterDetailsService implements UserDetailsService {

    private final TheaterRepository theaterRepository;

    public CustomTheaterDetailsService(TheaterRepository theaterRepository) {
        this.theaterRepository = theaterRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Theater theater = theaterRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Theater not found with email: " + username));

        return new TheaterUserDetails(theater);
    }
}
