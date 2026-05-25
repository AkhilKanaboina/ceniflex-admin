package com.ceniflex.ceniflex_admin.repository;

import com.ceniflex.ceniflex_admin.model.TheaterDisplay;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TheaterDisplayRepository extends JpaRepository<TheaterDisplay, Long> {
}
