package com.voting.controller;

import com.voting.model.Election;
import com.voting.service.ElectionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/election")
public class ElectionController {

    @Autowired private ElectionService electionService;

    private boolean isAdmin(HttpSession s) { return "admin".equals(s.getAttribute("role")); }

    @GetMapping("/status")
    public ResponseEntity<?> getStatus() {
        Election e = electionService.getOrCreate();
        return ResponseEntity.ok(toMap(e));
    }

    @PostMapping("/start")
    public ResponseEntity<?> start(HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body(Map.of("error","Forbidden","message","Admin access required"));
        return ResponseEntity.ok(toMap(electionService.start()));
    }

    @PostMapping("/end")
    public ResponseEntity<?> end(HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body(Map.of("error","Forbidden","message","Admin access required"));
        return ResponseEntity.ok(toMap(electionService.end()));
    }

    private Map<String, Object> toMap(Election e) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("status", e.getStatus());
        m.put("startedAt", e.getStartedAt() != null ? e.getStartedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null);
        m.put("endedAt", e.getEndedAt() != null ? e.getEndedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null);
        m.put("totalVotes", electionService.getTotalVotes());
        return m;
    }
}
