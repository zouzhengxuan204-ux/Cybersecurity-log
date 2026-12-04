# Complete program flowcharts

These Mermaid diagrams divide the complete algorithm into readable procedures. A rounded endpoint labelled Return goes back to the calling diagram. Every menu operation is covered below. Exact field predicates and all helper algorithms are also given in Pseudocode.md.

## Main menu and exit

```mermaid
flowchart TD
    A([Start]) --> B[Create arrays and Scanner; count zero; changed false]
    B --> C[Print startup details and data directory]
    C --> D[Display menu]
    D --> E[readInt from 0 to 8]
    E --> F{Choice}
    F -->|1| G[addIncident]
    F -->|2| H[displayAllIncidents]
    F -->|3| I[searchIncident]
    F -->|4| J[Print buildStatistics]
    F -->|5| K[Print buildRepeatedSystems]
    F -->|6| L[saveIncidents]
    F -->|7| M[loadIncidents]
    F -->|8| N[generateSummaryReport]
    G --> D
    H --> D
    I --> D
    J --> D
    K --> D
    L --> D
    M --> D
    N --> D
    F -->|0| O{Session changed?}
    O -->|No| T[Print goodbye and close Scanner]
    O -->|Yes| P[readInt save choice from 0 to 1]
    P --> Q{Save requested?}
    Q -->|No| T
    Q -->|Yes| R[saveIncidents]
    R --> S{Success?}
    S -->|Yes| T
    S -->|No| U[Print failure and return to menu]
    U --> D
    T --> V([End])
    W[Ended input from any console reader] --> X[Report EOF and unsaved changes if present]
    X --> Y[Close Scanner]
    Y --> V
```

## Input validation and adding

```mermaid
flowchart TD
    A([addIncident]) --> B{Capacity reached?}
    B -->|Yes| C[Print storage full]
    C --> Z([Return])
    B -->|No| D[Read and uppercase ID]
    D --> E{Valid ID and no existing match?}
    E -->|No| F[Print validation or duplicate message]
    F --> D
    E -->|Yes| G[readText system then type]
    G --> H[Read date]
    H --> I{Correct shape and real date in allowed years?}
    I -->|No| J[Print invalid date]
    J --> H
    I -->|Yes| K[readInt impact then urgency from 1 to 3]
    K --> L[storeIncident: classify and write all seven arrays at count]
    L --> M[Increment count and set changed true]
    M --> N[Print ID score and category]
    N --> Z
```

```mermaid
flowchart TD
    A([readInt]) --> B[readLine and parse integer]
    B --> C{Parse successful and in range?}
    C -->|No| D[Print format or range error]
    D --> B
    C -->|Yes| E([Return integer])
    F([readText]) --> G[readLine]
    G --> H{Length 1 to 80; no pipe or control character?}
    H -->|No| I[Print text requirements]
    I --> G
    H -->|Yes| J([Return text])
    K([readLine]) --> L[Print prompt and read full Scanner line]
    L --> M{Input available?}
    M -->|Yes| N[Trim surrounding whitespace]
    N --> O([Return String])
    M -->|No| P[Propagate ended-input exception to main]
```

## Risk classification

```mermaid
flowchart TD
    A([Validated impact and urgency]) --> B[calculateRiskScore: impact plus urgency]
    B --> C{Score at most LOW_MAX_SCORE?}
    C -->|Yes| D([Return LOW])
    C -->|No| E{Score at most MEDIUM_MAX_SCORE?}
    E -->|Yes| F([Return MEDIUM])
    E -->|No| G([Return HIGH])
```

## Display, format and search

```mermaid
flowchart TD
    A([displayAllIncidents]) --> B{Count zero?}
    B -->|Yes| C[Print no incidents]
    B -->|No| D[Set i to zero]
    D --> E{i less than count?}
    E -->|Yes| F[Print formatIncident at i]
    F --> G[Increment i]
    G --> E
    E -->|No| Z([Return])
    C --> Z
    H([searchIncident]) --> I[Read trimmed search ID]
    I --> J[findIncidentIndex: set i to zero]
    J --> K{i less than count?}
    K -->|No| L[Return minus one; print not found]
    K -->|Yes| M{ID matches ignoring case?}
    M -->|No| N[Increment i]
    N --> K
    M -->|Yes| O[Return i; print formatIncident at i]
    L --> Z
    O --> Z
    P([formatIncident with occupied index]) --> Q[Read seven arrays and calculate score]
    Q --> R[Build labelled multiline String]
    R --> S([Return formatted String])
```

## Statistics and repeated systems

```mermaid
flowchart TD
    A([buildStatistics]) --> B[Set LOW MEDIUM HIGH counts and i to zero]
    B --> C{i less than incidentCount?}
    C -->|Yes| D[Switch category and increment matching counter]
    D --> E[Increment i]
    E --> C
    C -->|No| F[Set percentage to 0.0]
    F --> G{Total greater than zero?}
    G -->|Yes| H[Percentage equals HIGH count times 100.0 divided by total]
    G -->|No| I[Format counts and percentage to two decimals]
    H --> I
    I --> J([Return statistics String])
    K([buildRepeatedSystems]) --> L[Set i zero and foundRepeated false; initialise result]
    L --> M{i less than count?}
    M -->|Yes| N[Scan names at indices before i]
    N --> O{Name already counted?}
    O -->|Yes| V[Increment i]
    O -->|No| P[Loop over all records and count names equal ignoring case]
    P --> Q{At least two matches?}
    Q -->|Yes| R[Append name and count; foundRepeated true]
    Q -->|No| V
    R --> V
    V --> M
    M -->|No| S{Any repeated systems?}
    S -->|No| T[Append no repeated systems]
    S -->|Yes| U([Return result])
    T --> U
```

## Loading and validation of file rows

```mermaid
flowchart TD
    A([loadIncidents]) --> B[Zero loaded skipped corrected and lineNumber]
    B --> C[Open UTF-8 reader]
    C --> D{Next line exists?}
    D -->|No| X[Close reader]
    D -->|Yes| E[Increment lineNumber; remove first-line BOM if present]
    E --> F{Blank line?}
    F -->|Yes| D
    F -->|No| G[Split on pipe retaining empty fields]
    G --> H{Exactly seven fields?}
    H -->|No| W[Print line error and increment skipped]
    H -->|Yes| I[Trim fields and validate ID text and date]
    I --> J{Fields valid?}
    J -->|No| W
    J -->|Yes| K[Parse impact and urgency]
    K --> L{Integers from 1 to 3?}
    L -->|No| W
    L -->|Yes| M{Recognised risk label?}
    M -->|No| W
    M -->|Yes| N{Duplicate ID or full capacity?}
    N -->|Yes| W
    N -->|No| O[Recalculate category]
    O --> P{Saved category differs?}
    P -->|Yes| Q[Print correction and increment corrected]
    P -->|No| R[storeIncident and increment loaded]
    Q --> R
    R --> D
    W --> D
    C -. File error .-> Y[Report read failure; retain existing and already loaded records]
    D -. File error .-> Y
    Y --> X
    X --> Z[Print load counts]
    Z --> ZZ([Return])
```

## Saving, reporting and write errors

```mermaid
flowchart TD
    A([saveIncidents]) --> B[Loop through occupied indices; build seven-field lines]
    B --> C[writeTextFile for incidents.txt]
    C --> D{Success?}
    D -->|Yes| E[Clear changed flag and print saved count]
    E --> F([Return true])
    D -->|No| G([Return false])
    H([generateSummaryReport]) --> I[Build title course reference and provisional rules]
    I --> J[Append statistics and repeated-system results]
    J --> K{Count zero?}
    K -->|Yes| L[Append no incidents]
    K -->|No| M[Loop through records and append formatIncident]
    L --> N[Print report]
    M --> N
    N --> O[writeTextFile for summary_report.txt]
    O --> P{Success?}
    P -->|Yes| Q[Print report written]
    P -->|No| R([Return])
    Q --> R
    S([writeTextFile]) --> T[Write UTF-8 content to temporary file]
    T --> U[Move temporary file to target with replacement]
    U --> V([Return true])
    T -. IO or security error .-> W[Print filename and error]
    U -. IO or security error .-> W
    W --> XX([Return false])
```
