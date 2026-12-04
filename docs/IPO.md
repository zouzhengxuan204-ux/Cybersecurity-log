# Input Process Output

| Input | Process | Output |
| --- | --- | --- |
| Menu choice 0–8 | Validate integer; select operation with switch; repeat menu | Requested screen or exit |
| ID, system, type, date, impact, urgency | Validate all fields; search for duplicates; classify; store at shared array index | Added incident, score and risk category |
| Stored arrays | Loop from 0 to incidentCount − 1 | All incident details |
| Search ID | Trim; compare IDs ignoring case | Matching record or not-found message |
| Risk categories | Count LOW, MEDIUM, HIGH; calculate HIGH × 100.0 / total with zero guard | Total, three counts, HIGH percentage |
| System names | Visit each distinct name once; count equal names ignoring case | Systems with at least two records |
| Current arrays | Format seven pipe-separated fields per line; write UTF-8 | incidents.txt |
| incidents.txt lines | Check seven fields, valid values, duplicates and capacity; recalculate risk; append valid records | Loaded/skipped/corrected counts and row diagnostics |
| Current arrays and provisional rules | Reuse record, statistics, and repeated-system formatting | Console summary and summary_report.txt |

All summaries use the current in-memory session. Saving or loading does not automatically regenerate an existing summary report; choose option 8 after changing the data.
