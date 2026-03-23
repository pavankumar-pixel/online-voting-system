package com.voting.repository;

import com.voting.model.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface CandidateRepository extends JpaRepository<Candidate, Long> {
    @Query("SELECT c FROM Candidate c ORDER BY c.id ASC")
    List<Candidate> findAllOrdered();
}
