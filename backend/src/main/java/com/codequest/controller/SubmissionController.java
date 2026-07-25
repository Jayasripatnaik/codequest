package com.codequest.controller;

import com.codequest.dto.SubmissionResultResponse;
import com.codequest.dto.SubmitCodeRequest;
import com.codequest.entity.User;
import com.codequest.service.SubmissionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/challenges")
public class SubmissionController {

    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<?> submit(@PathVariable Long id,
                                     @Valid @RequestBody SubmitCodeRequest request,
                                     @AuthenticationPrincipal User user) {
        try {
            SubmissionResultResponse result = submissionService.submit(user, id, request.getCode());
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new AuthController.ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new AuthController.ErrorResponse("Execution failed: " + e.getMessage()));
        }
    }
}
