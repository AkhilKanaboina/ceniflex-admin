package com.ceniflex.show_service.repository;

import com.ceniflex.show_service.model.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShowRepository extends JpaRepository<Show, Long> {
    List<Show> findByTheaterIdOrderByShowDateAscShowTimeAsc(Long theaterId);
}
