# Testing documentation

Executed on **2026-11-26, Asia/Shanghai**, on Windows using **javac 26.0.2 / Java 26.0.2**. The final source compiled successfully with Java 8 target compatibility and zero diagnostics:

```powershell
javac -encoding UTF-8 --release 8 -Xlint:all,-options -d work\classes outputs\CybersecurityIncidentSystem\CybersecurityIncidentSystem.java
```

This command was run from the parent workspace; `work/classes` held temporary compiler output. For normal use, run the simpler commands in README from the project folder. Java 8 compatibility was checked by compilation; a Java 8 runtime and the Eclipse/VS Code graphical launch workflows were not exercised.

The first menu/classifier prototype also compiled and ran before feature expansion. An initial final-build command had a PowerShell quoting error in its Java language option; quoting the option fixed the command. There were no final Java source compilation errors.

## How evidence was collected

A development runner launched the compiled application as a separate Java process for each scenario, supplied line-based console input, captured stdout/stderr/exit status, and asserted expected messages and file contents. Each scenario used an isolated working directory under the workspace's `work/test-runs` folder, so error fixtures did not replace the deliverable sample data. T03 deliberately reused T02's directory in a fresh process to test persistence.

The transcripts are in [test-results](test-results/); each contains the exact input, actual console output, stderr, and exit code. The transcripts use `<workspace>` for the local path. The personal details in the console banner and report header were removed for publication. Inputs and test results are preserved. The [machine-readable results](test-results/results.json) list all assertions by scenario summary. All 16 runs exited with code 0 and empty stderr. “PASS” below means the stated assertions were actually run, not that every possible input was tested.

## Three normal input and output sets

Use menu 1 for each record in a fresh session:

| Set | ID | System | Type | Date | Impact | Urgency | Actual score/category |
| --- | --- | --- | --- | --- | --- | --- | --- |
| A | INC001 | Web Server | Brute Force Attack | 2026-11-26 | 3 | 2 | 5 / HIGH |
| B | INC002 | Email Server | Suspicious Email | 2026-11-25 | 1 | 1 | 2 / LOW |
| C | INC003 | web server | Unauthorized Login Attempt | 2026-11-26 | 2 | 2 | 4 / MEDIUM |

Actual output excerpts from [T02](test-results/T02_console_add.txt):

```text
Added INC001. Risk score: 5; Risk category: HIGH
Added INC002. Risk score: 2; Risk category: LOW
Added INC003. Risk score: 4; Risk category: MEDIUM
RISK STATISTICS
Total incidents: 3
LOW: 1
MEDIUM: 1
HIGH: 1
HIGH-risk percentage: 33.33%
SYSTEMS WITH REPEATED INCIDENTS
Web Server: 2 incidents
Saved 3 incident(s) to incidents.txt.
```

Menu 3 with `inc001` finds INC001; `MISSING` produces `Incident not found: MISSING` in T01. The lowercase system name in set C intentionally demonstrates grouping without case. The delivered sample file uses the spelling `Web Server` for both matching records.

## Complete executed scenario results

| ID | Inputs and condition | Expected and observed result | Result |
| --- | --- | --- | --- |
| [T01](test-results/T01_sample_workflow.txt) | Load supplied three rows; display; search `inc001` and `MISSING`; statistics; repeated systems; report; save | 3 loaded; found/missing responses; LOW/MEDIUM/HIGH each 1; 33.33%; Web Server 2; correct generated report and unchanged saved rows | PASS |
| [T02](test-results/T02_console_add.txt) | Add sets A, B, C above; statistics; repeated systems; save | Scores 5/2/4 map to HIGH/LOW/MEDIUM; total 3; case-insensitive grouping; three saved rows | PASS |
| [T03](test-results/T03_restart_roundtrip.txt) | Restart on T02's saved file; load twice; display/statistics; save | First load 3; second load skips 3 duplicates; total remains 3; saved bytes identical | PASS |
| [T04](test-results/T04_all_risk_pairs.txt) | Add all nine pairs of impact and urgency from 1–3 | Every category agrees with the table below; total 9, category counts 3 each, HIGH 33.33% | PASS |
| [T05](test-results/T05_invalid_console.txt) | Menu text/9/−1/blank; bad/blank/21-character IDs; blank/pipe/81-character text; invalid dates; text/decimal/overflow/out-of-range levels; duplicate ID | Errors and retries; only two valid rows saved; 2024-02-29 accepted; total 2, LOW 1, HIGH 1, HIGH 50.00% | PASS |
| [T06](test-results/T06_malformed_file.txt) | Two valid rows, one with wrong recognised risk; 12 malformed/duplicate rows and a blank line | 2 loaded, 12 skipped, 1 corrected; blank ignored; corrected HIGH saved; HIGH 50.00% | PASS |
| [T07](test-results/T07_empty_and_missing.txt) | Empty session; display/search/stats/repeated; load missing file; generate report | Empty/not-found messages; read error handled; total 0; 0.00%; empty report generated | PASS |
| [T08](test-results/T08_capacity.txt) | File containing 101 unique LOW incidents; attempt one more add | 100 loaded, 1 skipped; add refused as full; total 100 without overflow | PASS |
| [T09](test-results/T09_write_failure.txt) | Both output filenames occupied by nonempty directories; add record; save/report; request save on exit | Both writes fail with messages; failed exit save returns to menu; total 1 retained; marker files unchanged | PASS |
| [T10](test-results/T10_partial_input.txt) | Input ends after menu 1, ID, and system | Clean EOF message; no incomplete record saved and no data file created | PASS |
| [T11](test-results/T11_utf8_bom.txt) | UTF-8 file with BOM and two Chinese system/type values | 2 loaded; Chinese text preserved; repeated-system count 2; UTF-8 save matches original content without optional BOM | PASS |
| [T12](test-results/T12_empty_file.txt) | Load empty file; statistics; save empty session | 0 loaded/0 skipped; 0.00%; zero-byte file saved | PASS |
| [T13](test-results/T13_merge_existing.txt) | Add M1 with session data; file has conflicting M1 and new M2; load/save | M1 retained unchanged; M2 appended; 1 loaded and 1 skipped | PASS |
| [T14](test-results/T14_save_on_exit.txt) | Add one HIGH incident; statistics; exit with save choice 1 | HIGH 100.00%; file contains the HIGH record; clean exit | PASS |
| [T15](test-results/T15_invalid_utf8.txt) | Existing valid session record; load file containing invalid UTF-8 bytes | Read failure handled; existing incident retained; total 1 and LOW 1 | PASS |
| [T16](test-results/T16_missing_preserves_session.txt) | Existing unsaved record; load missing file | Error handled; total remains 1 and LOW remains 1 | PASS |

## Risk boundaries tested

| Impact | Urgency | Score | Expected | Actual |
| --- | --- | --- | --- | --- |
| 1 | 1 | 2 | LOW | LOW |
| 1 | 2 | 3 | LOW | LOW |
| 1 | 3 | 4 | MEDIUM | MEDIUM |
| 2 | 1 | 3 | LOW | LOW |
| 2 | 2 | 4 | MEDIUM | MEDIUM |
| 2 | 3 | 5 | HIGH | HIGH |
| 3 | 1 | 4 | MEDIUM | MEDIUM |
| 3 | 2 | 5 | HIGH | HIGH |
| 3 | 3 | 6 | HIGH | HIGH |

## Invalid file fixture

T06 includes: an incorrect but recognised risk label, a case-insensitive duplicate, a line without separators, an empty system, impossible date `2026-02-29`, impact `x`, impact `0`, urgency `4`, risk `UNKNOWN`, an empty final category, ID containing a space, integer overflow, and an embedded tab in a system name. A final valid MEDIUM row verifies that processing continues after errors. Each nonblank rejected row contributes one to skipped; correcting a recognised label contributes to corrected and still loads the row.

## Repeat the main tests manually

1. Use a copy of the project folder for experimentation. Compile and run it.
2. Choose 7, 2, 3 (`inc001`), 3 (`MISSING`), 4, 5, 8, 6, 0. Compare the results with T01 and inspect both text files.
3. Start a new run, choose 7 twice, then 4. Verify 3 loaded followed by 3 skipped duplicates and total 3. Choose 0 and answer 0 to the exit-save prompt if you do not want to write.
4. Start a fresh run without loading. Use menu 1 to enter the three sets above. Enter invalid values before valid ones to reproduce validation. Use the exact line inputs at the top of T05's transcript if needed.
5. For a malformed-file test, edit a copied `incidents.txt` with the cases described above and choose 7. For a missing-file test, rename that copied file before launching and choose 7. Keep the deliverable examples separate.

The assertions verify current rules and specified workflows. They do not establish performance at large scale, real attack detection, crash recovery, concurrent access safety, or correctness under lecturer rules that have not yet been provided.
