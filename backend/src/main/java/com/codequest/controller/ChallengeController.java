package com.codequest.controller;

import com.codequest.entity.Challenge;
import com.codequest.entity.TestCase;
import com.codequest.repository.ChallengeRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/challenges")
public class ChallengeController {

    private final ChallengeRepository challengeRepository;

    public ChallengeController(ChallengeRepository challengeRepository) {
        this.challengeRepository = challengeRepository;
    }

    @GetMapping
    public List<Map<String, Object>> listChallenges() {
        return challengeRepository.findAll().stream()
                .map(c -> Map.<String, Object>of(
                        "id", c.getId(),
                        "title", c.getTitle(),
                        "difficulty", c.getDifficulty()
                ))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getChallenge(@PathVariable Long id) {
        return challengeRepository.findById(id)
                .map(c -> ResponseEntity.ok(toDetail(c)))
                .orElse(ResponseEntity.notFound().build());
    }

    // Only expose visible (non-hidden) test cases to the client
    private Map<String, Object> toDetail(Challenge c) {
        List<Map<String, Object>> visibleTestCases = c.getTestCases().stream()
                .filter(tc -> !tc.isHidden())
                .map(tc -> Map.<String, Object>of(
                        "input", tc.getInputJson(),
                        "expectedOutput", tc.getExpectedOutput()
                ))
                .collect(Collectors.toList());

        return Map.of(
                "id", c.getId(),
                "title", c.getTitle(),
                "description", c.getDescription(),
                "difficulty", c.getDifficulty(),
                "methodSignature", c.getMethodSignature(),
                "starterCode", c.getStarterCode(),
                "visibleTestCases", visibleTestCases
        );
    }
}
