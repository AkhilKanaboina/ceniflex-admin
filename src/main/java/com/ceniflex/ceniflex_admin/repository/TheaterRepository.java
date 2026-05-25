package com.ceniflex.ceniflex_admin.repository;

import com.ceniflex.ceniflex_admin.model.Theater;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TheaterRepository extends JpaRepository<Theater, Long> {
    Optional<Theater> findByEmail(String email);
}
