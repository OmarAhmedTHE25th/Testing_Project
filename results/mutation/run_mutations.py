#!/usr/bin/env python3
"""Controlled mutation testing harness for com.banking production classes.

Applies one mutant at a time, compiles, executes the JUnit 5 suite for package
`com.banking`, records KILLED/SURVIVED status and exact killing test methods,
and restores the original source file with SHA-256 verification after every run.
"""

from __future__ import annotations

import argparse
import csv
import difflib
import hashlib
import json
from pathlib import Path
import subprocess
import sys
import tempfile

REPO_ROOT = Path(__file__).resolve().parents[2]
M2_REPO = Path.home() / ".m2" / "repository"

JUNIT_JARS = [
    M2_REPO / "org/junit/jupiter/junit-jupiter-api/5.10.2/junit-jupiter-api-5.10.2.jar",
    M2_REPO / "org/junit/jupiter/junit-jupiter-engine/5.10.2/junit-jupiter-engine-5.10.2.jar",
    M2_REPO / "org/junit/jupiter/junit-jupiter-params/5.10.2/junit-jupiter-params-5.10.2.jar",
    M2_REPO / "org/junit/platform/junit-platform-commons/1.10.2/junit-platform-commons-1.10.2.jar",
    M2_REPO / "org/junit/platform/junit-platform-engine/1.10.2/junit-platform-engine-1.10.2.jar",
    M2_REPO / "org/junit/platform/junit-platform-launcher/1.10.2/junit-platform-launcher-1.10.2.jar",
    M2_REPO / "org/opentest4j/opentest4j/1.3.0/opentest4j-1.3.0.jar",
    M2_REPO / "org/apiguardian/apiguardian-api/1.1.2/apiguardian-api-1.1.2.jar",
]

RUNNER_JAVA = """
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.engine.support.descriptor.MethodSource;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectPackage;

public class MutationJUnitRunner {
    public static void main(String[] args) {
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectPackage("com.banking"))
                .build();
        Launcher launcher = LauncherFactory.create();
        SummaryGeneratingListener summaryListener = new SummaryGeneratingListener();
        Set<String> failedMethods = new LinkedHashSet<>();

        launcher.registerTestExecutionListeners(summaryListener, new TestExecutionListener() {
            @Override
            public void executionFinished(TestIdentifier id, TestExecutionResult result) {
                if (id.isTest() && result.getStatus() != TestExecutionResult.Status.SUCCESSFUL) {
                    id.getSource().ifPresentOrElse(src -> {
                        if (src instanceof MethodSource ms) {
                            String cls = ms.getJavaClass().getSimpleName();
                            int dollar = ms.getClassName().indexOf('$');
                            if (dollar >= 0) {
                                String outer = ms.getClassName().substring(ms.getClassName().lastIndexOf('.') + 1);
                                failedMethods.add(outer + "#" + ms.getMethodName());
                            } else {
                                failedMethods.add(cls + "#" + ms.getMethodName());
                            }
                        } else {
                            failedMethods.add(id.getDisplayName());
                        }
                    }, () -> failedMethods.add(id.getDisplayName()));
                }
            }
        });

        launcher.execute(request);
        TestExecutionSummary s = summaryListener.getSummary();
        System.out.println("SUMMARY|" + s.getTestsStartedCount() + "|" + s.getTestsSucceededCount() + "|" + s.getTotalFailureCount());
        for (String m : failedMethods) {
            System.out.println("KILLER|" + m);
        }
        System.exit(s.getTotalFailureCount() > 0 ? 1 : 0);
    }
}
"""

MUTANTS = [
    {
        "id": "M01",
        "file": "src/main/java/com/banking/model/Account.java",
        "line": 16,
        "type": "ROR (Boundary <= to <)",
        "original": 'if (status.equals("Closed") || amount <= 0) {',
        "mutated": 'if (status.equals("Closed") || amount < 0) {',
        "equivalent": False,
        "defect": "Allows zero-amount ($0.00) deposits to succeed",
    },
    {
        "id": "M02",
        "file": "src/main/java/com/banking/model/Account.java",
        "line": 16,
        "type": "COR (Guard Removal)",
        "original": 'if (status.equals("Closed") || amount <= 0) {',
        "mutated": "if (amount <= 0) {",
        "equivalent": False,
        "defect": "Allows deposits into Closed accounts",
    },
    {
        "id": "M03",
        "file": "src/main/java/com/banking/model/Account.java",
        "line": 19,
        "type": "AOR (Arithmetic += to -=)",
        "original": "balance += amount;",
        "mutated": "balance -= amount;",
        "equivalent": False,
        "defect": "Subtracts deposited amount from balance",
    },
    {
        "id": "M04",
        "file": "src/main/java/com/banking/model/Account.java",
        "line": 24,
        "type": "COR (Guard Removal)",
        "original": 'if (status.equals("Closed") || status.equals("Suspended")) {',
        "mutated": 'if (status.equals("Closed")) {',
        "equivalent": False,
        "defect": "Allows withdrawals from Suspended accounts",
    },
    {
        "id": "M05",
        "file": "src/main/java/com/banking/model/Account.java",
        "line": 27,
        "type": "ROR (Boundary > to >=)",
        "original": "if (amount > balance) {",
        "mutated": "if (amount >= balance) {",
        "equivalent": False,
        "defect": "Blocks valid full-balance withdrawal (amount == balance)",
    },
    {
        "id": "M06",
        "file": "src/main/java/com/banking/model/Account.java",
        "line": 30,
        "type": "AOR (Arithmetic -= to +=)",
        "original": "balance -= amount;",
        "mutated": "balance += amount;",
        "equivalent": False,
        "defect": "Adds withdrawn amount to balance instead of subtracting",
    },
    {
        "id": "M07",
        "file": "src/main/java/com/banking/controller/AccountService.java",
        "line": 15,
        "type": "ROR (Boundary <= to <)",
        "original": "if (account == null || amount <= 0) return false;",
        "mutated": "if (account == null || amount < 0) return false;",
        "equivalent": False,
        "defect": "Permits $0.00 withdrawal through AccountService",
    },
    {
        "id": "M08",
        "file": "src/main/java/com/banking/controller/AccountService.java",
        "line": 21,
        "type": "CNG (Conditional Negation)",
        "original": 'if (!"Verified".equals(source.getStatus())) return false;',
        "mutated": 'if ("Verified".equals(source.getStatus())) return false;',
        "equivalent": False,
        "defect": "Blocks transfers from Verified accounts",
    },
    {
        "id": "M09",
        "file": "src/main/java/com/banking/controller/AccountService.java",
        "line": 22,
        "type": "ROR (Boundary > to >=)",
        "original": "if (amount <= 0 || amount > source.getBalance()) return false;",
        "mutated": "if (amount <= 0 || amount >= source.getBalance()) return false;",
        "equivalent": False,
        "defect": "Blocks transfer equal to full source balance",
    },
    {
        "id": "M10",
        "file": "src/main/java/com/banking/controller/AccountService.java",
        "line": 23,
        "type": "ROR ($1,000 Limit > to >=)",
        "original": "if (amount > DAILY_TRANSFER_LIMIT || (dailyTransferred + amount) > DAILY_TRANSFER_LIMIT) {",
        "mutated": "if (amount >= DAILY_TRANSFER_LIMIT || (dailyTransferred + amount) > DAILY_TRANSFER_LIMIT) {",
        "equivalent": False,
        "defect": "Rejects valid single transfer at exact $1,000.00 limit",
    },
    {
        "id": "M11",
        "file": "src/main/java/com/banking/controller/AccountService.java",
        "line": 23,
        "type": "ROR ($1,000 Cumulative > to >=)",
        "original": "if (amount > DAILY_TRANSFER_LIMIT || (dailyTransferred + amount) > DAILY_TRANSFER_LIMIT) {",
        "mutated": "if (amount > DAILY_TRANSFER_LIMIT || (dailyTransferred + amount) >= DAILY_TRANSFER_LIMIT) {",
        "equivalent": False,
        "defect": "Rejects valid cumulative transfers totaling exact $1,000.00",
    },
    {
        "id": "M12",
        "file": "src/main/java/com/banking/controller/AccountService.java",
        "line": 23,
        "type": "AOR (Arithmetic + to -)",
        "original": "if (amount > DAILY_TRANSFER_LIMIT || (dailyTransferred + amount) > DAILY_TRANSFER_LIMIT) {",
        "mutated": "if (amount > DAILY_TRANSFER_LIMIT || (dailyTransferred - amount) > DAILY_TRANSFER_LIMIT) {",
        "equivalent": False,
        "defect": "Subtracts transfer amount in cumulative daily-limit check",
    },
    {
        "id": "M13",
        "file": "src/main/java/com/banking/controller/AccountService.java",
        "line": 29,
        "type": "AOR (Arithmetic += to -=)",
        "original": "dailyTransferred += amount;",
        "mutated": "dailyTransferred -= amount;",
        "equivalent": False,
        "defect": "Decrements dailyTransferred accumulator after transfer",
    },
    {
        "id": "M14",
        "file": "src/main/java/com/banking/controller/AccountService.java",
        "line": 34,
        "type": "RVR (Return Value)",
        "original": "return dailyTransferred;",
        "mutated": "return 0.0;",
        "equivalent": False,
        "defect": "getDailyTransferred() always returns 0.0 instead of tracked total",
    },
    {
        "id": "M15",
        "file": "src/main/java/com/banking/controller/ClientController.java",
        "line": 17,
        "type": "CNG (Conditional Negation)",
        "original": 'return success ? "Deposit successful" : "Deposit failed";',
        "mutated": 'return !success ? "Deposit successful" : "Deposit failed";',
        "equivalent": False,
        "defect": "Inverts deposit result message returned by ClientController",
    },
    {
        "id": "M16",
        "file": "src/main/java/com/banking/controller/ClientController.java",
        "line": 27,
        "type": "CNG (Conditional Negation)",
        "original": 'return success ? "Transfer successful" : TRANSFER_FAILED_MSG;',
        "mutated": 'return !success ? "Transfer successful" : TRANSFER_FAILED_MSG;',
        "equivalent": False,
        "defect": "Inverts transfer result message returned by ClientController",
    },
    {
        "id": "M17",
        "file": "src/main/java/com/banking/credit/CreditScoreService.java",
        "line": 41,
        "type": "CNG (Conditional Negation)",
        "original": 'if (!"Verified".equals(accountStatus)) {',
        "mutated": 'if ("Verified".equals(accountStatus)) {',
        "equivalent": False,
        "defect": "Rejects Verified accounts and allows unverified states",
    },
    {
        "id": "M18",
        "file": "src/main/java/com/banking/credit/CreditScoreService.java",
        "line": 60,
        "type": "ROR (Boundary <= to <)",
        "original": "if (amount <= HIGH_VALUE_THRESHOLD) {",
        "mutated": "if (amount < HIGH_VALUE_THRESHOLD) {",
        "equivalent": False,
        "defect": "Treats exact $500.00 request as high-value (> $500)",
    },
    {
        "id": "M19",
        "file": "src/main/java/com/banking/credit/CreditScoreService.java",
        "line": 64,
        "type": "ROR (Boundary >= to >)",
        "original": "if (creditScore >= HIGH_VALUE_MIN_SCORE) {",
        "mutated": "if (creditScore > HIGH_VALUE_MIN_SCORE) {",
        "equivalent": False,
        "defect": "Rejects high-value request at exact credit score 600",
    },
    {
        "id": "M20",
        "file": "src/main/java/com/banking/credit/CreditScoreService.java",
        "line": 85,
        "type": "ROR (Boundary < to <=)",
        "original": "if (creditScore < MIN_CREDIT_SCORE || creditScore > MAX_CREDIT_SCORE) {",
        "mutated": "if (creditScore <= MIN_CREDIT_SCORE || creditScore > MAX_CREDIT_SCORE) {",
        "equivalent": False,
        "defect": "Throws IllegalArgumentException at valid boundary score 300",
    },
    {
        "id": "M21",
        "file": "src/main/java/com/banking/controller/AccountService.java",
        "line": 22,
        "type": "COR (Equivalent Redundant Guard)",
        "original": "if (amount <= 0 || amount > source.getBalance()) return false;",
        "mutated": "if (amount <= 0) return false;",
        "equivalent": True,
        "defect": "Equivalent: source.withdraw(amount) on L26 enforces identical amount > balance check with zero prior side effects",
    },
]


def sha256(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


def compile_sources(main_out: Path, test_out: Path, runner_dir: Path, junit_cp: str) -> None:
    main_files = sorted(str(p) for p in (REPO_ROOT / "src/main/java").rglob("*.java"))
    test_files = sorted(str(p) for p in (REPO_ROOT / "src/test/java").rglob("*.java"))
    main_out.mkdir(parents=True, exist_ok=True)
    test_out.mkdir(parents=True, exist_ok=True)

    subprocess.run(["javac", "-d", str(main_out), *main_files], check=True)
    subprocess.run(
        ["javac", "-cp", f"{main_out}:{junit_cp}", "-d", str(test_out), *test_files],
        check=True,
    )
    runner_java = runner_dir / "MutationJUnitRunner.java"
    runner_java.write_text(RUNNER_JAVA, encoding="utf-8")
    subprocess.run(
        ["javac", "-cp", f"{junit_cp}", "-d", str(runner_dir), str(runner_java)],
        check=True,
    )


def recompile_main(main_out: Path) -> None:
    main_files = sorted(str(p) for p in (REPO_ROOT / "src/main/java").rglob("*.java"))
    subprocess.run(["javac", "-d", str(main_out), *main_files], check=True)


def execute_junit(main_out: Path, test_out: Path, runner_dir: Path, junit_cp: str) -> tuple[int, int, int, list[str]]:
    cp = f"{main_out}:{test_out}:{runner_dir}:{junit_cp}"
    proc = subprocess.run(["java", "-cp", cp, "MutationJUnitRunner"], capture_output=True, text=True)
    started = succeeded = failed = 0
    killers: list[str] = []
    for line in proc.stdout.splitlines():
        if line.startswith("SUMMARY|"):
            _, s_run, s_ok, s_fail = line.split("|")
            started, succeeded, failed = int(s_run), int(s_ok), int(s_fail)
        elif line.startswith("KILLER|"):
            killers.append(line.split("|", 1)[1])
    if started == 0:
        raise RuntimeError(f"JUnit execution failed to discover tests:\n{proc.stdout}\n{proc.stderr}")
    return started, succeeded, failed, killers


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--tag", required=True, choices=["baseline", "final"])
    args = parser.parse_args()

    for jar in JUNIT_JARS:
        if not jar.exists():
            raise FileNotFoundError(f"Missing JUnit jar in local Maven repo: {jar}")
    junit_cp = ":".join(str(j) for j in JUNIT_JARS)

    out_dir = REPO_ROOT / "results" / "mutation"
    diffs_dir = out_dir / "diffs"
    diffs_dir.mkdir(parents=True, exist_ok=True)

    # Snapshot SHA-256 of every production source file before starting
    prod_files = sorted((REPO_ROOT / "src/main/java").rglob("*.java"))
    original_hashes = {p: sha256(p) for p in prod_files}

    with tempfile.TemporaryDirectory(prefix="mutation_build_") as tmp:
        tmp_path = Path(tmp)
        main_out = tmp_path / "main"
        test_out = tmp_path / "test"
        runner_dir = tmp_path / "runner"
        runner_dir.mkdir()

        compile_sources(main_out, test_out, runner_dir, junit_cp)
        base_run, base_ok, base_fail, base_killers = execute_junit(main_out, test_out, runner_dir, junit_cp)
        if base_fail != 0:
            raise RuntimeError(f"Unmutated suite had {base_fail} failures: {base_killers}")
        print(f"[{args.tag.upper()}] Unmutated check passed: {base_ok}/{base_run} tests passing.")

        results = []
        for m in MUTANTS:
            target_path = REPO_ROOT / m["file"]
            orig_bytes = target_path.read_bytes()
            orig_text = orig_bytes.decode("utf-8")
            orig_lines = orig_text.splitlines(keepends=True)
            idx = m["line"] - 1

            try:
                target_line = orig_lines[idx]
                if m["original"] not in target_line:
                    raise ValueError(
                        f"{m['id']}: Expected '{m['original']}' on {m['file']}:{m['line']}, got '{target_line.strip()}'"
                    )
                mutated_line = target_line.replace(m["original"], m["mutated"], 1)
                mutated_lines = list(orig_lines)
                mutated_lines[idx] = mutated_line
                mutated_text = "".join(mutated_lines)

                diff_text = "".join(
                    difflib.unified_diff(
                        orig_lines,
                        mutated_lines,
                        fromfile=f"a/{m['file']}",
                        tofile=f"b/{m['file']}",
                    )
                )
                (diffs_dir / f"{m['id']}.diff").write_text(diff_text, encoding="utf-8")

                target_path.write_text(mutated_text, encoding="utf-8")
                recompile_main(main_out)
                t_run, t_ok, t_fail, killers = execute_junit(main_out, test_out, runner_dir, junit_cp)

                if t_fail > 0:
                    status = "KILLED"
                elif m["equivalent"]:
                    status = "EQUIVALENT (SURVIVED)"
                else:
                    status = "SURVIVED"

                results.append(
                    {
                        "mutant_id": m["id"],
                        "file_line": f"{m['file']}:{m['line']}",
                        "short_file_line": f"{Path(m['file']).name}:{m['line']}",
                        "mutation_type": m["type"],
                        "original": m["original"],
                        "mutated": m["mutated"],
                        "equivalent": m["equivalent"],
                        "defect": m["defect"],
                        "status": status,
                        "tests_run": t_run,
                        "failures": t_fail,
                        "killing_tests": killers,
                    }
                )
                killer_str = ", ".join(killers) if killers else "—"
                print(f"  {m['id']} ({Path(m['file']).name}:{m['line']}) -> {status} | {killer_str}")
            finally:
                target_path.write_bytes(orig_bytes)
                if sha256(target_path) != original_hashes[target_path]:
                    raise RuntimeError(f"SHA-256 mismatch restoring {target_path}!")

        recompile_main(main_out)

    # Final integrity check across all production files
    for p, expected_hash in original_hashes.items():
        if sha256(p) != expected_hash:
            raise RuntimeError(f"Production file modified after run: {p}")

    non_eq = [r for r in results if not r["equivalent"]]
    killed = [r for r in non_eq if r["status"] == "KILLED"]
    survived = [r for r in non_eq if r["status"] != "KILLED"]
    eq_count = len(results) - len(non_eq)
    score = (len(killed) / len(non_eq)) * 100.0

    summary = {
        "tag": args.tag,
        "tests_in_suite": base_run,
        "total_mutants": len(results),
        "equivalent_mutants": eq_count,
        "non_equivalent_mutants": len(non_eq),
        "killed": len(killed),
        "survived_non_equivalent": len(survived),
        "mutation_score_percent": round(score, 2),
        "results": results,
    }

    (out_dir / f"{args.tag}_results.json").write_text(json.dumps(summary, indent=2), encoding="utf-8")
    with (out_dir / f"{args.tag}_results.csv").open("w", newline="", encoding="utf-8") as f:
        writer = csv.writer(f)
        writer.writerow(
            ["mutant_id", "file:line", "mutation_type", "original", "mutated", "status", "killing_test"]
        )
        for r in results:
            writer.writerow(
                [
                    r["mutant_id"],
                    r["file_line"],
                    r["mutation_type"],
                    r["original"],
                    r["mutated"],
                    r["status"],
                    "; ".join(r["killing_tests"]) if r["killing_tests"] else "None",
                ]
            )

    print(
        f"[{args.tag.upper()}] Total={len(results)} | Non-Equivalent={len(non_eq)} | "
        f"Equivalent={eq_count} | Killed={len(killed)} | Survived={len(survived)} | "
        f"Mutation Score={score:.1f}%"
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())
