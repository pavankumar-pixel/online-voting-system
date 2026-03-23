package com.voting.controller;

import com.voting.service.ResultsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/results")
public class ResultsController {

    @Autowired private ResultsService resultsService;

    @GetMapping
    public ResponseEntity<?> getResults() {
        return ResponseEntity.ok(resultsService.getResults());
    }
}
