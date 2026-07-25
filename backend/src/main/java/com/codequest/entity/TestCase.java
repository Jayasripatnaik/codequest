package com.codequest.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "test_cases")
public class TestCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "challenge_id")
    private Challenge challenge;

    // JSON array of arguments to pass to the method, e.g. "[[5,3,9,1]]"
    // (one element per method parameter)
    @Column(length = 2000)
    private String inputJson;

    // Expected return value as a plain string, e.g. "9"
    @Column(length = 1000)
    private String expectedOutput;

    // Hidden test cases are used for scoring but not shown to the user
    private boolean hidden = false;

    public TestCase() {}

    public TestCase(Challenge challenge, String inputJson, String expectedOutput, boolean hidden) {
        this.challenge = challenge;
        this.inputJson = inputJson;
        this.expectedOutput = expectedOutput;
        this.hidden = hidden;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Challenge getChallenge() { return challenge; }
    public void setChallenge(Challenge challenge) { this.challenge = challenge; }

    public String getInputJson() { return inputJson; }
    public void setInputJson(String inputJson) { this.inputJson = inputJson; }

    public String getExpectedOutput() { return expectedOutput; }
    public void setExpectedOutput(String expectedOutput) { this.expectedOutput = expectedOutput; }

    public boolean isHidden() { return hidden; }
    public void setHidden(boolean hidden) { this.hidden = hidden; }
}
