package com.codequest.config;

import com.codequest.entity.Challenge;
import com.codequest.entity.TestCase;
import com.codequest.repository.ChallengeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final ChallengeRepository challengeRepository;

    public DataSeeder(ChallengeRepository challengeRepository) {
        this.challengeRepository = challengeRepository;
    }

    @Override
    public void run(String... args) {
        if (challengeRepository.count() > 0) return;

        Challenge c1 = new Challenge();
        c1.setTitle("Find the Largest Number");
        c1.setDescription("Given an integer array, return its largest element.");
        c1.setDifficulty("EASY");
        c1.setMethodSignature("public int findLargest(int[] nums)");
        c1.setStarterCode("""
                public int findLargest(int[] nums) {
                    // Write your solution here

                }
                """);

        List<TestCase> testCases = new ArrayList<>();
        testCases.add(new TestCase(c1, "[5, 3, 9, 1]", "9", false));
        testCases.add(new TestCase(c1, "[-4, -1, -20]", "-1", false));
        testCases.add(new TestCase(c1, "[7]", "7", true));   // hidden
        testCases.add(new TestCase(c1, "[2, 2, 2]", "2", true)); // hidden
        c1.setTestCases(testCases);

        challengeRepository.save(c1);

        Challenge c2 = new Challenge();
        c2.setTitle("Sum of Array");
        c2.setDescription("Given an integer array, return the sum of all its elements.");
        c2.setDifficulty("EASY");
        c2.setMethodSignature("public int sumArray(int[] nums)");
        c2.setStarterCode("""
                public int sumArray(int[] nums) {
                    // Write your solution here

                }
                """);

        List<TestCase> testCases2 = new ArrayList<>();
        testCases2.add(new TestCase(c2, "[1, 2, 3, 4]", "10", false));
        testCases2.add(new TestCase(c2, "[-5, 5]", "0", false));
        testCases2.add(new TestCase(c2, "[100]", "100", true));
        c2.setTestCases(testCases2);

        challengeRepository.save(c2);
    }
}
