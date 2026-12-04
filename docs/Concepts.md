# Java concepts used in the program

## Variables and data types

| Type | Example | Reason |
| --- | --- | --- |
| `String` | `id`, `date`, `riskCategories[i]` | Names, labels, and exact date text |
| `int` | `impact`, `urgency`, `incidentCount`, loop indices | Whole-number levels and counts |
| `double` | `highPercentage` | Percentages can have a fractional part |
| `boolean` | `alreadyCounted`, `foundRepeated`, `hasUnsavedChanges` | True/false decisions and session status |

`static final` constants name the capacity, filenames, and provisional thresholds. For example, `LOW_MAX_SCORE` avoids repeating the literal `3` in classification logic. `100.0`, rather than integer `100`, ensures floating-point division: `1 * 100.0 / 3` is approximately `33.3333`, displayed as `33.33%`.

## Parallel arrays

| Index | incidentIds | affectedSystems | incidentTypes | incidentDates | impactLevels | urgencyLevels | riskCategories |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 0 | INC001 | Web Server | Brute Force Attack | 2026-11-26 | 3 | 2 | HIGH |
| 1 | INC002 | Email Server | Suspicious Email | 2026-11-25 | 1 | 1 | LOW |
| 2 | INC003 | Web Server | Unauthorized Login Attempt | 2026-11-26 | 2 | 2 | MEDIUM |

There are 100 slots in each array, but only indices `0` through `incidentCount - 1` are occupied. With three records, `incidentCount == 3`; the next free position is index 3. Unused String entries are `null`, and unused int entries are zero. Loops stop before unused positions.

`storeIncident` is the only method that appends records. It writes all seven fields at the same index and increments `incidentCount` once afterward. This prevents an ID from accidentally belonging to a different system or score. Capacity and duplicate checks must happen before this method is called.

## Loops

| Loop | Location | Purpose |
| --- | --- | --- |
| `do-while` | main menu | Show the menu at least once and repeat until 0 |
| `do-while` | date input | Ask for a date at least once, repeat if invalid |
| `while (true)` | integer, text, and ID input | Keep retrying until a valid value returns or breaks |
| `while (readLine != null)` | file loading | Process every file line until EOF |
| `for` | display, search, statistics, save, report | Visit each occupied array entry |
| Nested `for` | repeated systems | Skip names counted earlier and count matching names |

For repeated systems at index `i`, first search indices before `i`. If the name appeared earlier, skip it. Otherwise, count matches across all records. Output only counts of at least two. With 100 records, the simple quadratic scan is adequate; it becomes less suitable for much larger datasets.

## Selection

`switch (choice)` chooses menu actions. `if / else if / else` maps the risk score to categories. Other `if` checks prevent duplicate IDs, invalid dates, full arrays, and division by zero. A second `switch` counts LOW, MEDIUM, and HIGH records. `break` stops a switch case or a search loop; `continue` moves to the next file line.

## Methods, parameters and scope

The seven arrays and `incidentCount` have class scope because several operations need them. Input values, counters and index variables have method or block scope. For example, `highCount` exists only inside `buildStatistics`, so it is recomputed on every call and cannot retain an old result between reports.

`findIncidentIndex(id)` accepts the requested ID and returns an index; `-1` means absent. `classifyRisk(impact, urgency)` returns a String. `writeTextFile(fileName, content)` returns a boolean so callers know whether it is safe to report success and clear the changed flag. Shared class state simplifies this first-year project but means methods must preserve the array/count invariant.

## Console input and exception handling

All console input uses `Scanner.nextLine()`; integers are then parsed with `Integer.parseInt`. This avoids mixing token-based `nextInt()` with line-based input. `NumberFormatException` handles text, decimal values, and integers too large for `int`. Range checks handle values such as 0 or 4 for indicator levels.

`LocalDate.parse` checks calendar validity, including leap years; the program first checks the exact date shape and then rejects year zero. Its exception becomes a simple false result. File loading catches `IllegalArgumentException` per row (including its subtype `NumberFormatException`) so a bad row does not stop later valid rows.

`IOException` and `SecurityException` are caught around file operations. `NoSuchElementException` in main handles an ended console input stream. Input gathered for an incomplete incident is local and has not yet been stored. The reader uses try-with-resources to close automatically; the Scanner closes in `finally`.

## Files

`Files.newBufferedReader` reads UTF-8 text one line at a time. `split("\\|", -1)` separates seven fields: the pipe must be escaped because split uses a regular expression; `-1` preserves empty final fields so missing categories are detected. No header is used. `Files.write` writes bytes using UTF-8, and `Files.move` replaces the target after the temporary write succeeds.

Only text files persist between program runs. Arrays are in memory and start empty again. A summary is a snapshot: regenerate it after data or classification changes. The data file and report are separate; creating a report does not clear the unsaved-data flag.
