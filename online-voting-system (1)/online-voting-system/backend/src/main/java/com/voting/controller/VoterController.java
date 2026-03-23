package com.voting.controller;

import com.voting.model.Voter;
import com.voting.service.VoterService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/voters")
public class VoterController {

    @Autowired private VoterService voterService;

    private boolean isAdmin(HttpSession s) { return "admin".equals(s.getAttribute("role")); }

    @GetMapping
    public ResponseEntity<?> getAll(HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body(Map.of("error","Forbidden","message","Admin access required"));
        return ResponseEntity.ok(voterService.getAll().stream().map(this::toMap).toList());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, String> body, HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body(Map.of("error","Forbidden","message","Admin access required"));
        String voterId = body.get("voterId"), name = body.get("name"), password = body.get("password");
        if (voterId == null || name == null || password == null)
            return ResponseEntity.badRequest().body(Map.of("error","Bad Request","message","Voter ID, name, and password are required"));
        if (voterService.existsByVoterId(voterId))
            return ResponseEntity.badRequest().body(Map.of("error","Bad Request","message","Voter ID already exists"));
        Voter v = voterService.create(voterId, name, password, body.get("email"));
        return ResponseEntity.status(201).body(toMap(v));
    }

    private Map<String, Object> toMap(Voter v) {
        return Map.of(
            "id", v.getId(),
            "voterId", v.getVoterId(),
            "name", v.getName(),
            "email", v.getEmail() != null ? v.getEmail() : "",
            "hasVoted", v.isHasVoted(),
            "createdAt", v.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        );
    }
}
