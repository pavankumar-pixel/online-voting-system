package com.voting.service;

import com.voting.model.Admin;
import com.voting.model.Voter;
import com.voting.repository.AdminRepository;
import com.voting.repository.VoterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class AuthService {

    @Autowired private AdminRepository adminRepository;
    @Autowired private VoterRepository voterRepository;

    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest((password + "voting_salt_2024").getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new RuntimeException("Hash error", e);
        }
    }

    public Optional<Admin> loginAdmin(String username, String password) {
        return adminRepository.findByUsername(username)
                .filter(a -> a.getPasswordHash().equals(hashPassword(password)));
    }

    public Optional<Voter> loginVoter(String voterId, String password) {
        return voterRepository.findByVoterId(voterId)
                .filter(v -> v.getPasswordHash().equals(hashPassword(password)));
    }
}
