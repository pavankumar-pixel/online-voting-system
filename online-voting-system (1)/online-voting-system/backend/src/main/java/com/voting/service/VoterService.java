package com.voting.service;

import com.voting.model.Voter;
import com.voting.repository.VoterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class VoterService {

    @Autowired private VoterRepository voterRepository;

    public List<Voter> getAll() {
        return voterRepository.findAll();
    }

    public Optional<Voter> getById(Long id) {
        return voterRepository.findById(id);
    }

    public boolean existsByVoterId(String voterId) {
        return voterRepository.existsByVoterId(voterId);
    }

    public Voter create(String voterId, String name, String password, String email) {
        Voter v = new Voter();
        v.setVoterId(voterId);
        v.setName(name);
        v.setPasswordHash(AuthService.hashPassword(password));
        v.setEmail(email);
        return voterRepository.save(v);
    }

    public Voter save(Voter voter) {
        return voterRepository.save(voter);
    }
}
