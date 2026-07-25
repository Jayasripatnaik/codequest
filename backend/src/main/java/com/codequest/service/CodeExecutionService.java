package com.codequest.service;

import com.codequest.dto.SubmissionResultResponse;
import com.codequest.entity.Challenge;
import com.codequest.entity.TestCase;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * V1 code runner.
 *
 * IMPORTANT: this compiles and runs submitted Java code directly on the host
 * using the JDK's javac/java tools. That is fine for local learning/dev use,
 * but it is NOT safe to expose to untrusted users on the internet, because
 * submitted code runs with the same privileges as the server process.
 *
 * Before deploying this publicly, replace this with execution inside a
 * locked-down container (no network, capped CPU/memory, short timeout,
 * read-only filesystem except a scratch dir) - e.g. run each submission in
 * a throwaway Docker container via a job queue, as sketched in the project
 * design doc (Spring Boot -> Queue -> Isolated Code Runner).
 */
@Service
public class CodeExecutionService {

    private static final int TIMEOUT_SECONDS = 10;

    public SubmissionResultResponse run(Challenge challenge, String userMethodCode) throws IOException, InterruptedException {
        Path workDir = Files.createTempDirectory("codequest-" + UUID.randomUUID());

        try {
            String solutionSource = buildSolutionSource(userMethodCode);
            String mainSource = buildMainSource(challenge);

            Files.writeString(workDir.resolve("Solution.java"), solutionSource);
            Files.writeString(workDir.resolve("Main.java"), mainSource);

            String compileOutput = compile(workDir);
            if (compileOutput != null) {
                return failedCompilation(challenge, compileOutput);
            }

            String runOutput = execute(workDir);
            return parseResults(challenge, runOutput);

        } finally {
            deleteRecursively(workDir);
        }
    }

    private String buildSolutionSource(String userMethodCode) {
        return """
                import java.util.*;

                public class Solution {
                %s
                }
                """.formatted(userMethodCode);
    }

    // Generates a Main class that calls Solution.<method> for each test case
    // and prints "PASS"/"FAIL" lines that we parse afterwards.
    // V1 supports a single int[] parameter, e.g. findLargest(int[] nums).
    // Extend this method to support more parameter shapes as you add challenges.
    private String buildMainSource(Challenge challenge) {
        String methodName = extractMethodName(challenge.getMethodSignature());

        StringBuilder sb = new StringBuilder();
        sb.append("import java.util.*;\n\n");
        sb.append("public class Main {\n");
        sb.append("    public static void main(String[] args) {\n");
        sb.append("        Solution solution = new Solution();\n");

        int idx = 0;
        for (TestCase tc : challenge.getTestCases()) {
            // inputJson looks like: [5, 3, 9, 1]  (a single int[] argument)
            sb.append("        try {\n");
            sb.append("            int[] input").append(idx).append(" = new int[]").append(toJavaArrayLiteral(tc.getInputJson())).append(";\n");
            sb.append("            Object result").append(idx).append(" = solution.").append(methodName).append("(input").append(idx).append(");\n");
            sb.append("            System.out.println(\"RESULT|").append(idx).append("|\" + result").append(idx).append(");\n");
            sb.append("        } catch (Exception e) {\n");
            sb.append("            System.out.println(\"ERROR|").append(idx).append("|\" + e);\n");
            sb.append("        }\n");
            idx++;
        }

        sb.append("    }\n");
        sb.append("}\n");
        return sb.toString();
    }

    // Converts "[5, 3, 9, 1]" into "{5, 3, 9, 1}" for use in a Java array literal
    private String toJavaArrayLiteral(String inputJson) {
        String trimmed = inputJson.trim();
        if (trimmed.startsWith("[")) trimmed = trimmed.substring(1);
        if (trimmed.endsWith("]")) trimmed = trimmed.substring(0, trimmed.length() - 1);
        return "{" + trimmed + "}";
    }

    private String extractMethodName(String methodSignature) {
        // methodSignature e.g. "public int findLargest(int[] nums)"
        int parenIndex = methodSignature.indexOf('(');
        String beforeParen = methodSignature.substring(0, parenIndex).trim();
        String[] parts = beforeParen.split("\\s+");
        return parts[parts.length - 1];
    }

    private String compile(Path workDir) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder("javac", "Solution.java", "Main.java");
        pb.directory(workDir.toFile());
        pb.redirectErrorStream(true);
        Process process = pb.start();

        String output = readAll(process.getInputStream());
        boolean finished = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            return "Compilation timed out";
        }

        return process.exitValue() == 0 ? null : output;
    }

    private String execute(Path workDir) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder("java", "-cp", ".", "Main");
        pb.directory(workDir.toFile());
        pb.redirectErrorStream(true);
        Process process = pb.start();

        String output = readAll(process.getInputStream());
        boolean finished = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            return "Execution timed out";
        }
        return output;
    }

    private String readAll(InputStream is) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] data = new byte[4096];
        int read;
        while ((read = is.read(data)) != -1) {
            buffer.write(data, 0, read);
        }
        return buffer.toString();
    }

    private SubmissionResultResponse parseResults(Challenge challenge, String runOutput) {
        List<TestCase> testCases = challenge.getTestCases();
        List<SubmissionResultResponse.TestCaseResult> results = new ArrayList<>();

        int passed = 0;
        for (int i = 0; i < testCases.size(); i++) {
            TestCase tc = testCases.get(i);
            String marker = "RESULT|" + i + "|";
            String actual = null;

            for (String line : runOutput.split("\n")) {
                if (line.startsWith(marker)) {
                    actual = line.substring(marker.length()).trim();
                    break;
                }
            }

            boolean testPassed = actual != null && actual.equals(tc.getExpectedOutput().trim());
            if (testPassed) passed++;

            results.add(new SubmissionResultResponse.TestCaseResult(
                    tc.isHidden() ? "hidden" : tc.getInputJson(),
                    tc.isHidden() ? "hidden" : tc.getExpectedOutput(),
                    actual == null ? "no output" : actual,
                    testPassed,
                    tc.isHidden()
            ));
        }

        SubmissionResultResponse response = new SubmissionResultResponse();
        response.setTotalTests(testCases.size());
        response.setPassedTests(passed);
        response.setPassedAll(passed == testCases.size() && !testCases.isEmpty());
        response.setOutput(runOutput);
        response.setResults(results);
        return response;
    }

    private SubmissionResultResponse failedCompilation(Challenge challenge, String compileOutput) {
        SubmissionResultResponse response = new SubmissionResultResponse();
        response.setTotalTests(challenge.getTestCases().size());
        response.setPassedTests(0);
        response.setPassedAll(false);
        response.setOutput("COMPILE ERROR:\n" + compileOutput);
        response.setResults(new ArrayList<>());
        return response;
    }

    private void deleteRecursively(Path path) throws IOException {
        if (!Files.exists(path)) return;
        try (var walk = Files.walk(path)) {
            walk.sorted((a, b) -> b.compareTo(a)).forEach(p -> {
                try { Files.delete(p); } catch (IOException ignored) {}
            });
        }
    }
}
