package com.codequest.repository;

import com.codequest.entity.Submission;
import com.codequest.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByUserOrderByCreatedAtDesc(User user);
}
