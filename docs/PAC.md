# Problem Analysis Chart

| Area | Analysis |
| --- | --- |
| Problem | Record reported cybersecurity incidents and summarise risk and repeated affected systems. |
| Given data | Incident ID, affected system, incident type, date, impact 1–3, urgency 1–3. |
| Required results | Classified records, search results, category counts, HIGH percentage, repeated-system counts, saved records, summary report. |
| Processing | Validate inputs; reject duplicate IDs; sum impact and urgency; classify score; scan arrays; group system names; read and write text. |
| Storage | Seven parallel arrays and a count of occupied positions, maximum 100 records. |
| Rules | Provisional LOW ≤ 3, MEDIUM ≤ 4, otherwise HIGH, after validating impact and urgency. |
| Error handling | Retry invalid console input; skip invalid or duplicate file rows; report missing or unwritable files; return to menu. |
| Success criteria | Menu remains usable, stored records remain consistent, statistics agree with records, and saved records load correctly. |

Normal tests use three incidents spanning all categories. Boundary tests cover all nine impact/urgency combinations, an empty session, real and invalid leap dates, and array capacity. Invalid tests cover malformed numbers, duplicate IDs, invalid fields, missing files, and malformed file rows.
