package com.voting.service;

import com.voting.model.Election;
import com.voting.repository.ElectionRepository;
import com.voting.repository.VoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class ElectionService {

    @Autowired private ElectionRepository electionRepository;
    @Autowired private VoteRepository voteRepository;

    public Election getOrCreate() {
        return electionRepository.findFirstByOrderByIdAsc().orElseGet(() -> {
            Election e = new Election();
            e.setStatus("not_started");
            return electionRepository.save(e);
        });
    }

    public long getTotalVotes() {
        return voteRepository.count();
    }

    public Election start() {
        Election e = getOrCreate();
        e.setStatus("active");
        e.setStartedAt(LocalDateTime.now());
        e.setUpdatedAt(LocalDateTime.now());
        return electionRepository.save(e);
    }

    public Election end() {
        Election e = getOrCreate();
        e.setStatus("ended");
        e.setEndedAt(LocalDateTime.now());
        e.setUpdatedAt(LocalDateTime.now());
        return electionRepository.save(e);
    }
}
