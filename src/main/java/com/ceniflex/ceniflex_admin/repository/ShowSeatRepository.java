package com.ceniflex.ceniflex_admin.repository;

import com.ceniflex.ceniflex_admin.model.ShowSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {
    List<ShowSeat> findByShowtimeId(Long showtimeId);
    void deleteByShowtimeId(Long showtimeId);
}
