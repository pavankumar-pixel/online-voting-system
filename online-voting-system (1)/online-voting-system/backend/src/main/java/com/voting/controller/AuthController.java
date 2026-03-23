package com.voting.controller;

import com.voting.model.Admin;
import com.voting.model.Voter;
import com.voting.repository.VoterRepository;
import com.voting.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired private AuthService authService;
    @Autowired private VoterRepository voterRepository;

    @PostMapping("/admin/login")
    public ResponseEntity<?> adminLogin(@RequestBody Map<String, String> body, HttpSession session) {
        String username = body.get("username");
        String password = body.get("password");
        if (username == null || password == null)
            return ResponseEntity.badRequest().body(error("Bad Request", "Username and password required"));

        Optional<Admin> admin = authService.loginAdmin(username, password);
        if (admin.isEmpty())
            return ResponseEntity.status(401).body(error("Unauthorized", "Invalid username or password"));

        session.setAttribute("role", "admin");
        session.setAttribute("adminId", admin.get().getId());
        session.setAttribute("adminUsername", admin.get().getUsername());

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("success", true);
        res.put("role", "admin");
        res.put("username", admin.get().getUsername());
        return ResponseEntity.ok(res);
    }

    @PostMapping("/admin/logout")
    public ResponseEntity<?> adminLogout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("success", true, "message", "Logged out"));
    }

    @PostMapping("/voter/login")
    public ResponseEntity<?> voterLogin(@RequestBody Map<String, String> body, HttpSession session) {
        String voterId = body.get("voterId");
        String password = body.get("password");
        if (voterId == null || password == null)
            return ResponseEntity.badRequest().body(error("Bad Request", "Voter ID and password required"));

        Optional<Voter> voter = authService.loginVoter(voterId, password);
        if (voter.isEmpty())
            return ResponseEntity.status(401).body(error("Unauthorized", "Invalid voter ID or password"));

        session.setAttribute("role", "voter");
        session.setAttribute("voterId", voter.get().getId());
        session.setAttribute("voterVoterId", voter.get().getVoterId());
        session.setAttribute("voterName", voter.get().getName());

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("success", true);
        res.put("role", "voter");
        res.put("voterId", voter.get().getVoterId());
        res.put("voterName", voter.get().getName());
        res.put("hasVoted", voter.get().isHasVoted());
        return ResponseEntity.ok(res);
    }

    @PostMapping("/voter/logout")
    public ResponseEntity<?> voterLogout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("success", true, "message", "Logged out"));
    }

    @GetMapping("/session")
    public ResponseEntity<?> getSession(HttpSession session) {
        String role = (String) session.getAttribute("role");
        if ("admin".equals(role)) {
            return ResponseEntity.ok(Map.of(
                "authenticated", true,
                "role", "admin",
                "username", session.getAttribute("adminUsername")
            ));
        } else if ("voter".equals(role)) {
            Long voterId = (Long) session.getAttribute("voterId");
            boolean hasVoted = voterRepository.findById(voterId)
                    .map(Voter::isHasVoted).orElse(false);
            Map<String, Object> res = new LinkedHashMap<>();
            res.put("authenticated", true);
            res.put("role", "voter");
            res.put("voterId", session.getAttribute("voterVoterId"));
            res.put("username", session.getAttribute("voterName"));
            res.put("hasVoted", hasVoted);
            return ResponseEntity.ok(res);
        }
        return ResponseEntity.ok(Map.of("authenticated", false, "role", null, "username", null));
    }

    private Map<String, String> error(String e, String msg) {
        return Map.of("error", e, "message", msg);
    }
}
