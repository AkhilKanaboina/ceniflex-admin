package com.ceniflex.show_service.repository;

import com.ceniflex.show_service.model.TheaterDisplay;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TheaterDisplayRepository extends JpaRepository<TheaterDisplay, Long> {
}
