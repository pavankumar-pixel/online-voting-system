package com.voting.controller;

import com.voting.model.Candidate;
import com.voting.service.CandidateService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/candidates")
public class CandidateController {

    @Autowired private CandidateService candidateService;

    private boolean isAdmin(HttpSession s) { return "admin".equals(s.getAttribute("role")); }
    private Map<String, String> forbidden() { return Map.of("error","Forbidden","message","Admin access required"); }

    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(candidateService.getAll().stream().map(this::toMap).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return candidateService.getById(id)
                .map(c -> ResponseEntity.ok((Object) toMap(c)))
                .orElse(ResponseEntity.status(404).body(Map.of("error","Not Found","message","Candidate not found")));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, String> body, HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body(forbidden());
        String name = body.get("name"), party = body.get("party");
        if (name == null || party == null)
            return ResponseEntity.badRequest().body(Map.of("error","Bad Request","message","Name and party are required"));
        Candidate c = candidateService.create(name, party, body.get("symbol"), body.get("photoUrl"), body.get("description"));
        return ResponseEntity.status(201).body(toMap(c));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Map<String, String> body, HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body(forbidden());
        String name = body.get("name"), party = body.get("party");
        if (name == null || party == null)
            return ResponseEntity.badRequest().body(Map.of("error","Bad Request","message","Name and party are required"));
        return candidateService.update(id, name, party, body.get("symbol"), body.get("photoUrl"), body.get("description"))
                .map(c -> ResponseEntity.ok((Object) toMap(c)))
                .orElse(ResponseEntity.status(404).body(Map.of("error","Not Found","message","Candidate not found")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body(forbidden());
        if (candidateService.delete(id))
            return ResponseEntity.ok(Map.of("success", true, "message", "Candidate deleted successfully"));
        return ResponseEntity.status(404).body(Map.of("error","Not Found","message","Candidate not found"));
    }

    private Map<String, Object> toMap(Candidate c) {
        return Map.of(
            "id", c.getId(),
            "name", c.getName(),
            "party", c.getParty(),
            "symbol", c.getSymbol() != null ? c.getSymbol() : "",
            "photoUrl", c.getPhotoUrl() != null ? c.getPhotoUrl() : "",
            "description", c.getDescription() != null ? c.getDescription() : "",
            "createdAt", c.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        );
    }
}
