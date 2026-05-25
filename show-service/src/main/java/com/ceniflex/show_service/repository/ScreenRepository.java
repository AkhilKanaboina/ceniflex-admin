package com.ceniflex.show_service.repository;

import com.ceniflex.show_service.model.Screen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ScreenRepository extends JpaRepository<Screen, Long> {
    Optional<Screen> findByNameAndTheaterId(String name, Long theaterId);
}
