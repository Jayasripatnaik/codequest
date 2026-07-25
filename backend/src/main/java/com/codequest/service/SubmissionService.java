package com.codequest.service;

import com.codequest.dto.SubmissionResultResponse;
import com.codequest.entity.Challenge;
import com.codequest.entity.Submission;
import com.codequest.entity.User;
import com.codequest.repository.ChallengeRepository;
import com.codequest.repository.SubmissionRepository;
import com.codequest.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class SubmissionService {

    private final ChallengeRepository challengeRepository;
    private final SubmissionRepository submissionRepository;
    private final UserRepository userRepository;
    private final CodeExecutionService codeExecutionService;

    public SubmissionService(ChallengeRepository challengeRepository,
                              SubmissionRepository submissionRepository,
                              UserRepository userRepository,
                              CodeExecutionService codeExecutionService) {
        this.challengeRepository = challengeRepository;
        this.submissionRepository = submissionRepository;
        this.userRepository = userRepository;
        this.codeExecutionService = codeExecutionService;
    }

    public SubmissionResultResponse submit(User user, Long challengeId, String code) throws IOException, InterruptedException {
        Challenge challenge = challengeRepository.findById(challengeId)
                .orElseThrow(() -> new IllegalArgumentException("Challenge not found"));

        SubmissionResultResponse result = codeExecutionService.run(challenge, code);

        int xpAwarded = 0;
        if (result.isPassedAll()) {
            xpAwarded = xpForDifficulty(challenge.getDifficulty());
            user.setTotalXp(user.getTotalXp() + xpAwarded);
            userRepository.save(user);
        }
        result.setXpAwarded(xpAwarded);

        Submission submission = new Submission();
        submission.setUser(user);
        submission.setChallenge(challenge);
        submission.setSubmittedCode(code);
        submission.setTotalTests(result.getTotalTests());
        submission.setPassedTests(result.getPassedTests());
        submission.setPassedAll(result.isPassedAll());
        submission.setXpAwarded(xpAwarded);
        submission.setOutput(result.getOutput());
        submissionRepository.save(submission);

        return result;
    }

    private int xpForDifficulty(String difficulty) {
        if (difficulty == null) return 10;
        return switch (difficulty.toUpperCase()) {
            case "EASY" -> 10;
            case "MEDIUM" -> 25;
            case "HARD" -> 50;
            default -> 10;
        };
    }
}
