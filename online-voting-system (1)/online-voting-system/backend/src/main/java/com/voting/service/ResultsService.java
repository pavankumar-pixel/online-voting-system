package com.voting.service;

import com.voting.model.Candidate;
import com.voting.repository.CandidateRepository;
import com.voting.repository.VoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ResultsService {

    @Autowired private CandidateRepository candidateRepository;
    @Autowired private VoteRepository voteRepository;
    @Autowired private ElectionService electionService;

    public Map<String, Object> getResults() {
        var election = electionService.getOrCreate();
        String electionStatus = election.getStatus();

        List<Candidate> candidates = candidateRepository.findAllOrdered();
        List<Object[]> voteCounts = voteRepository.countVotesByCandidate();

        Map<Long, Long> voteMap = new HashMap<>();
        for (Object[] row : voteCounts) {
            voteMap.put((Long) row[0], (Long) row[1]);
        }

        long totalVotes = voteMap.values().stream().mapToLong(Long::longValue).sum();

        List<Map<String, Object>> results = new ArrayList<>();
        for (Candidate c : candidates) {
            long count = voteMap.getOrDefault(c.getId(), 0L);
            double pct = totalVotes > 0 ? Math.round((count * 10000.0 / totalVotes)) / 100.0 : 0.0;
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("candidateId", c.getId());
            r.put("name", c.getName());
            r.put("party", c.getParty());
            r.put("symbol", c.getSymbol());
            r.put("photoUrl", c.getPhotoUrl());
            r.put("voteCount", count);
            r.put("percentage", pct);
            r.put("isWinner", false);
            results.add(r);
        }

        results.sort((a, b) -> Long.compare((Long) b.get("voteCount"), (Long) a.get("voteCount")));

        Map<String, Object> winner = null;
        if ("ended".equals(electionStatus) && !results.isEmpty() && (Long) results.get(0).get("voteCount") > 0) {
            results.get(0).put("isWinner", true);
            winner = results.get(0);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("electionStatus", electionStatus);
        response.put("totalVotes", totalVotes);
        response.put("results", results);
        response.put("winner", winner);
        return response;
    }
}
