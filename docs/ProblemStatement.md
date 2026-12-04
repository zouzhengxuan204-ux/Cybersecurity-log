# Problem statement and objectives

**Course:** CSS3100  
**Selected scenario:** Problem 27 — Cybersecurity Incident Log and Risk Classification System

An organisation needs a simple way to record reported cybersecurity incidents, classify their risk consistently, count incidents by risk category, and identify systems reported repeatedly. This console application processes manually entered or saved records to support human review. It does not detect attacks, inspect networks, or automatically protect external systems.

## Objectives

1. Record multiple incidents using arrays and validate each field before storing it.
2. Calculate a risk score from impact and urgency and assign LOW, MEDIUM, or HIGH.
3. Display, search, count, and summarise recorded incidents.
4. Save and load text records and generate a readable text report.
5. Demonstrate fundamental Java concepts with methods that can be explained individually.
6. Compare feasible designs and explain how input quality affects classifications and decisions.

## Lecturer requirements and project assumptions

The supplied `CSS3100_30_PBL_Problem_Scenarios.docx`, general instructions sections 1–6 and 8 and Problem 27, is the assignment source. It requires arrays, fundamental Java concepts, console and file operations, useful summaries, validation, a comparison of two designs, a module diagram, and a cause-and-effect or feedback cycle. Problem 27 says risk rules should come from the lecturer, but the supplied document does not give the numerical rules. No separate assessment rubric was supplied.

The following are implementation assumptions, not lecturer-confirmed criteria:

- Impact and urgency are integers from 1 to 3. Risk score = impact + urgency.
- Scores 2–3 are LOW, 4 is MEDIUM, and 5–6 are HIGH.
- Store at most 100 incidents in memory. The capacity is a named constant.
- IDs contain 1–20 ASCII letters, digits, underscores, or hyphens. Compare IDs without case and store them in uppercase.
- System names and incident types contain 1–80 printable characters and cannot contain `|`, the file separator. Trim surrounding whitespace; compare system names without case. Internal spaces remain significant.
- Dates must be real calendar dates in `yyyy-MM-dd`, years 0001–9999. Future dates are allowed for educational test data.
- Start with an empty session. Loading is explicit and merges records; existing IDs win. Saving replaces the data file with the current session.
- A stored risk category must be a recognised label, but it is recalculated from impact and urgency when loaded. This prevents old thresholds from silently controlling current reports.
- The saved and reported data are local educational examples. A human interprets the results.

The SDG 9 connection is support for better review of incidents affecting digital infrastructure. The project demonstrates information processing; it does not establish that infrastructure has become more secure.

## Academic integrity

This implementation and documentation were prepared with AI assistance. Students should review, adapt, test, and understand the work and disclose assistance in the form required by the lecturer. Do not claim that AI-generated work was independently authored or that these provisional rules were supplied by the lecturer.
