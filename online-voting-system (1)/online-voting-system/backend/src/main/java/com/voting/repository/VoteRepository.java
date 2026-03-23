package com.voting.repository;

import com.voting.model.Vote;
import com.voting.model.Voter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Map;

public interface VoteRepository extends JpaRepository<Vote, Long> {
    boolean existsByVoter(Voter voter);
    long count();

    @Query("SELECT v.candidate.id as candidateId, COUNT(v) as voteCount FROM Vote v GROUP BY v.candidate.id")
    List<Object[]> countVotesByCandidate();
}
