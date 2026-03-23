package com.voting.repository;

import com.voting.model.Election;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ElectionRepository extends JpaRepository<Election, Long> {
    Optional<Election> findFirstByOrderByIdAsc();
}
