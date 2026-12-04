# Comparison of two program designs

Both designs are feasible with standard Java, Scanner, and arrays. The comparison concerns how menu operations are organised, while keeping the required parallel-array storage.

| Criterion | Design A: one large main method | Design B: separate named methods, selected |
| --- | --- | --- |
| Structure | Menu, validation, classification, file operations, and reports are nested in main | main chooses an action; smaller methods carry out the work |
| Beginner advantage | A small prototype can be read from top to bottom | Each method has one recognisable purpose and can be explained separately |
| Validation | Repeated prompt code is easy to write initially but can diverge | readInt, isValidDate and isValidText reuse validation rules |
| Classification | Add and load code can accidentally use different thresholds | Both paths call the same classifyRisk method |
| Console/report consistency | Duplicated counting and formatting logic may disagree | Both use buildStatistics, buildRepeatedSystems and formatIncident |
| Change cost | A rule change requires locating several code sections | Named constants and shared methods concentrate the change |
| Testing | Long control paths make faults harder to isolate | Individual returns are easy to reason about and menu workflows can be tested end to end |
| Limitation | Large nested blocks become hard to trace | The reader must follow calls and understand shared class state |

## Why Design B was selected

The project has eight operations plus exit. Separating them makes the required methods, parameters, return values, and scope visible. `calculateRiskScore(impact, urgency)` returns an int; `classifyRisk` returns a String; `writeTextFile` returns success so main does not silently exit after a failed save. These relationships are easier to demonstrate than repeating their implementation inside one method.

The executed tests support the selected implementation: T04 verifies all nine risk combinations, T01 checks matching console/file summaries, T03 verifies save/reload consistency, and T06 shows that loaded inconsistent labels use the same classifier as newly entered incidents. T09 verifies that a file helper's false return changes the caller's behaviour by returning to the menu after a failed exit save. These are correctness observations, not a measured performance comparison with Design A; Design A was not implemented as a complete alternative.

## Storage trade-off and limitations

Parallel arrays directly meet the lecturer's array requirement and use familiar types. An `Incident[]` containing custom objects could keep each record together, but it would add constructors and object design to this introductory implementation. The selected approach requires all arrays to use the same index, which is why all appends go through `storeIncident`.

The program supports 100 records, uses linear ID searches and quadratic repeated-system counting, and builds small text outputs by String concatenation. These choices are sufficient for the stated limit but do not scale well. Loading merges rather than replaces records, so the first record for a given ID wins; users cannot edit or delete records through this menu. Spelling differences and internal spacing differences can split system counts. File operations are local and do not provide locking, authentication, encryption, or database transactions.

Risk scoring is intentionally simple and provisional. Different incident types with identical impact and urgency receive the same category. A wrong score or an unsuitable threshold can mislead a reviewer even when the Java implementation is correct. A future rule change must update classification, explanations, and test expectations together.
