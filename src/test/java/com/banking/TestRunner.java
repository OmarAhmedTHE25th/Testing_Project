package com.banking;

import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectPackage;

/**
 * Lightweight JUnit 5 Platform runner so tests can be executed directly with javac/java
 * when Maven is not installed on PATH.
 */
public class TestRunner {
    public static void main(String[] args) {
        String targetPackage = args.length > 0 ? args[0] : "com.banking";

        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectPackage(targetPackage))
                .build();

        Launcher launcher = LauncherFactory.create();
        SummaryGeneratingListener summaryListener = new SummaryGeneratingListener();

        TestExecutionListener consoleListener = new TestExecutionListener() {
            @Override
            public void executionFinished(TestIdentifier testIdentifier, TestExecutionResult result) {
                if (testIdentifier.isTest()) {
                    String status = switch (result.getStatus()) {
                        case SUCCESSFUL -> "PASS";
                        case FAILED -> "FAIL";
                        case ABORTED -> "ABORTED";
                    };
                    System.out.printf("[%s] %s%n", status, testIdentifier.getDisplayName());
                    result.getThrowable().ifPresent(t ->
                            System.out.printf("       -> %s: %s%n", t.getClass().getSimpleName(), t.getMessage()));
                }
            }
        };

        launcher.registerTestExecutionListeners(summaryListener, consoleListener);
        launcher.execute(request);

        TestExecutionSummary summary = summaryListener.getSummary();
        System.out.println("--------------------------------------------------");
        System.out.printf("Tests run: %d | Passed: %d | Failed: %d | Aborted: %d%n",
                summary.getTestsStartedCount(),
                summary.getTestsSucceededCount(),
                summary.getTestsFailedCount(),
                summary.getTestsAbortedCount());

        if (summary.getTotalFailureCount() > 0) {
            System.exit(1);
        }
    }
}
