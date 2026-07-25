package com.codequest.dto;

import java.util.List;

public class SubmissionResultResponse {
    private int totalTests;
    private int passedTests;
    private boolean passedAll;
    private int xpAwarded;
    private String output;
    private List<TestCaseResult> results;

    public static class TestCaseResult {
        public String input;
        public String expected;
        public String actual;
        public boolean passed;
        public boolean hidden;

        public TestCaseResult(String input, String expected, String actual, boolean passed, boolean hidden) {
            this.input = input;
            this.expected = expected;
            this.actual = actual;
            this.passed = passed;
            this.hidden = hidden;
        }
    }

    public int getTotalTests() { return totalTests; }
    public void setTotalTests(int totalTests) { this.totalTests = totalTests; }

    public int getPassedTests() { return passedTests; }
    public void setPassedTests(int passedTests) { this.passedTests = passedTests; }

    public boolean isPassedAll() { return passedAll; }
    public void setPassedAll(boolean passedAll) { this.passedAll = passedAll; }

    public int getXpAwarded() { return xpAwarded; }
    public void setXpAwarded(int xpAwarded) { this.xpAwarded = xpAwarded; }

    public String getOutput() { return output; }
    public void setOutput(String output) { this.output = output; }

    public List<TestCaseResult> getResults() { return results; }
    public void setResults(List<TestCaseResult> results) { this.results = results; }
}
