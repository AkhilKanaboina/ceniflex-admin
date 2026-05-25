package com.ceniflex.ceniflex_admin.security;

import com.ceniflex.ceniflex_admin.model.Theater;
import lombok.Getter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collections;

@Getter
public class TheaterUserDetails extends User {

    private final Long theaterId;
    private final String theaterName;
    private String token;

    public TheaterUserDetails(Theater theater) {
        super(theater.getEmail(), theater.getPassword(), Collections.singletonList(new SimpleGrantedAuthority(theater.getRole())));
        this.theaterId = theater.getId();
        this.theaterName = theater.getName();
    }

    public TheaterUserDetails(Long theaterId, String name, String email, String role, String token) {
        super(email, "", Collections.singletonList(new SimpleGrantedAuthority(role)));
        this.theaterId = theaterId;
        this.theaterName = name;
        this.token = token;
    }
}
