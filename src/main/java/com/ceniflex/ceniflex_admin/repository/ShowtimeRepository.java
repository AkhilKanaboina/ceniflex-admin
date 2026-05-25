package com.ceniflex.ceniflex_admin.repository;

import com.ceniflex.ceniflex_admin.model.Showtime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {
}
