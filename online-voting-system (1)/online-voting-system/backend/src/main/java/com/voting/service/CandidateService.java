package com.voting.service;

import com.voting.model.Candidate;
import com.voting.repository.CandidateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class CandidateService {

    @Autowired private CandidateRepository candidateRepository;

    public List<Candidate> getAll() {
        return candidateRepository.findAllOrdered();
    }

    public Optional<Candidate> getById(Long id) {
        return candidateRepository.findById(id);
    }

    public Candidate create(String name, String party, String symbol, String photoUrl, String description) {
        Candidate c = new Candidate();
        c.setName(name);
        c.setParty(party);
        c.setSymbol(symbol);
        c.setPhotoUrl(photoUrl);
        c.setDescription(description);
        return candidateRepository.save(c);
    }

    public Optional<Candidate> update(Long id, String name, String party, String symbol, String photoUrl, String description) {
        return candidateRepository.findById(id).map(c -> {
            c.setName(name);
            c.setParty(party);
            c.setSymbol(symbol);
            c.setPhotoUrl(photoUrl);
            c.setDescription(description);
            return candidateRepository.save(c);
        });
    }

    public boolean delete(Long id) {
        if (candidateRepository.existsById(id)) {
            candidateRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
