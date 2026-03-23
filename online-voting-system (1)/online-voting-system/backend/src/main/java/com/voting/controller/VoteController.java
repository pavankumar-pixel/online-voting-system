package com.voting.controller;

import com.voting.model.*;
import com.voting.repository.*;
import com.voting.service.ElectionService;
import com.voting.service.VoterService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/votes")
public class VoteController {

    @Autowired private VoteRepository voteRepository;
    @Autowired private VoterService voterService;
    @Autowired private CandidateRepository candidateRepository;
    @Autowired private ElectionService electionService;

    @PostMapping
    public ResponseEntity<?> castVote(@RequestBody Map<String, Object> body, HttpSession session) {
        if (!"voter".equals(session.getAttribute("role")))
            return ResponseEntity.status(403).body(Map.of("error","Forbidden","message","Voter access required"));

        Object candidateIdObj = body.get("candidateId");
        if (candidateIdObj == null)
            return ResponseEntity.badRequest().body(Map.of("error","Bad Request","message","Candidate ID is required"));

        Long candidateId = Long.parseLong(candidateIdObj.toString());
        Election election = electionService.getOrCreate();

        if (!"active".equals(election.getStatus()))
            return ResponseEntity.badRequest().body(Map.of("error","Bad Request","message","Voting is not currently active"));

        Long voterId = (Long) session.getAttribute("voterId");
        Optional<Voter> voterOpt = voterService.getById(voterId);
        if (voterOpt.isEmpty())
            return ResponseEntity.status(403).body(Map.of("error","Forbidden","message","Voter not found"));

        Voter voter = voterOpt.get();
        if (voter.isHasVoted())
            return ResponseEntity.badRequest().body(Map.of("error","Bad Request","message","You have already cast your vote"));

        Optional<Candidate> candidateOpt = candidateRepository.findById(candidateId);
        if (candidateOpt.isEmpty())
            return ResponseEntity.badRequest().body(Map.of("error","Bad Request","message","Invalid candidate"));

        Vote vote = new Vote();
        vote.setVoter(voter);
        vote.setCandidate(candidateOpt.get());
        voteRepository.save(vote);

        voter.setHasVoted(true);
        voterService.save(voter);

        return ResponseEntity.status(201).body(Map.of("success", true, "message", "Your vote has been cast successfully!"));
    }
}
