# Complete pseudocode

The procedures below correspond to all 22 Java methods. Arrays have capacity 100 and share the same occupied indices. Strings are assumed non-null when passed internally. A return ends the current method; exceptions follow the handlers described below.

## Shared state and main control

```text
CONSTANT MAX_INCIDENTS = 100
CONSTANT LOW_MAX_SCORE = 3, MEDIUM_MAX_SCORE = 4
CONSTANT DATA_FILE = "incidents.txt", REPORT_FILE = "summary_report.txt"
DECLARE String arrays incidentIds, affectedSystems, incidentTypes,
    incidentDates, riskCategories, each of length MAX_INCIDENTS
DECLARE int arrays impactLevels, urgencyLevels, each of length MAX_INCIDENTS
incidentCount = 0
hasUnsavedChanges = false

METHOD main(args)
    CREATE Scanner input
    PRINT title, course reference, provisional-rule notice, load hint and data folder
    TRY
        DO
            CALL displayMenu()
            choice = readInt(input, "Choose an option", 0, 8)
            SWITCH choice
                1: CALL addIncident(input)
                2: CALL displayAllIncidents()
                3: CALL searchIncident(input)
                4: PRINT buildStatistics()
                5: PRINT buildRepeatedSystems()
                6: CALL saveIncidents()
                7: CALL loadIncidents()
                8: CALL generateSummaryReport()
                0:
                    IF hasUnsavedChanges
                        answer = readInt(input, "Save session before exit", 0, 1)
                        IF answer = 1 AND saveIncidents() = false
                            PRINT save failed and returning to menu
                            choice = -1
                        END IF
                    END IF
                DEFAULT: PRINT invalid menu option
            END SWITCH
        WHILE choice != 0
        PRINT goodbye
    CATCH ended-input exception
        PRINT input ended; incomplete incident was not stored
        IF hasUnsavedChanges: PRINT unsaved changes were not written
    FINALLY
        CLOSE input
    END TRY
END METHOD

METHOD displayMenu()
    PRINT all options 1 through 8 and 0 with their names
END METHOD
```

## Console readers and validation

```text
METHOD readLine(input, prompt) RETURNS String
    PRINT prompt
    RETURN TRIM(input.nextLine())
    IF input has ended: exception propagates to main
END METHOD

METHOD readInt(input, prompt, minimum, maximum) RETURNS int
    WHILE true
        TRY
            value = PARSE_INTEGER(readLine(input, prompt))
            IF minimum <= value <= maximum: RETURN value
            PRINT allowed inclusive range
        CATCH NumberFormatException
            PRINT enter a whole number
        END TRY
    END WHILE
END METHOD

METHOD isValidText(text) RETURNS boolean
    IF length = 0 OR length > 80 OR text contains pipe: RETURN false
    FOR each character in text
        IF character is an ISO control character: RETURN false
    END FOR
    RETURN true
END METHOD

METHOD readText(input, prompt) RETURNS String
    WHILE true
        text = readLine(input, prompt)
        IF isValidText(text): RETURN text
        PRINT text requirements
    END WHILE
END METHOD

METHOD isValidId(id) RETURNS boolean
    RETURN id matches 1 to 20 ASCII letters, digits, underscores or hyphens
END METHOD

METHOD isValidDate(date) RETURNS boolean
    IF date does not match four digits, hyphen, two digits, hyphen, two digits
        RETURN false
    TRY
        parsedDate = LocalDate.parse(date)
        RETURN parsedDate.year >= 1
    CATCH DateTimeParseException
        RETURN false
    END TRY
END METHOD
```

## Adding, storing and classification

```text
METHOD addIncident(input)
    IF incidentCount = MAX_INCIDENTS
        PRINT storage full
        RETURN
    WHILE true
        id = UPPERCASE_ROOT(readLine(input, "Incident ID"))
        IF NOT isValidId(id): PRINT ID requirements
        ELSE IF findIncidentIndex(id) != -1: PRINT duplicate ID
        ELSE: BREAK
    END WHILE
    system = readText(input, "Affected system")
    type = readText(input, "Incident type")
    DO
        date = readLine(input, "Incident date")
        IF NOT isValidDate(date): PRINT invalid date
    WHILE NOT isValidDate(date)
    impact = readInt(input, "Impact", 1, 3)
    urgency = readInt(input, "Urgency", 1, 3)
    CALL storeIncident(id, system, type, date, impact, urgency)
    PRINT added ID, calculateRiskScore(impact, urgency), classifyRisk(impact, urgency)
END METHOD

METHOD storeIncident(id, system, type, date, impact, urgency)
    PRECONDITION: valid complete fields, unique ID, incidentCount < capacity
    incidentIds[incidentCount] = UPPERCASE_ROOT(id)
    affectedSystems[incidentCount] = system
    incidentTypes[incidentCount] = type
    incidentDates[incidentCount] = date
    impactLevels[incidentCount] = impact
    urgencyLevels[incidentCount] = urgency
    riskCategories[incidentCount] = classifyRisk(impact, urgency)
    incidentCount = incidentCount + 1
    hasUnsavedChanges = true
END METHOD

METHOD calculateRiskScore(impact, urgency) RETURNS int
    RETURN impact + urgency
END METHOD

METHOD classifyRisk(impact, urgency) RETURNS String
    PRECONDITION: impact and urgency are each 1 to 3
    score = calculateRiskScore(impact, urgency)
    IF score <= LOW_MAX_SCORE: RETURN "LOW"
    ELSE IF score <= MEDIUM_MAX_SCORE: RETURN "MEDIUM"
    ELSE: RETURN "HIGH"
END METHOD
```

## Display and search

```text
METHOD findIncidentIndex(id) RETURNS int
    FOR i = 0 TO incidentCount - 1
        IF incidentIds[i] equals id ignoring case: RETURN i
    END FOR
    RETURN -1
END METHOD

METHOD formatIncident(index) RETURNS String
    PRECONDITION: 0 <= index < incidentCount
    RETURN labelled ID, system, type, date, impact, urgency,
        calculateRiskScore(impactLevels[index], urgencyLevels[index]),
        and riskCategories[index], with line breaks
END METHOD

METHOD displayAllIncidents()
    IF incidentCount = 0
        PRINT no incidents recorded
        RETURN
    FOR i = 0 TO incidentCount - 1
        PRINT formatIncident(i)
    END FOR
END METHOD

METHOD searchIncident(input)
    id = readLine(input, "Search incident ID")
    index = findIncidentIndex(id)
    IF index = -1: PRINT incident not found
    ELSE: PRINT formatIncident(index)
END METHOD
```

## Summaries

```text
METHOD buildStatistics() RETURNS String
    lowCount = 0, mediumCount = 0, highCount = 0
    FOR i = 0 TO incidentCount - 1
        SWITCH riskCategories[i]
            "LOW": increment lowCount
            "MEDIUM": increment mediumCount
            "HIGH": increment highCount
            DEFAULT: no action
        END SWITCH
    END FOR
    highPercentage = 0.0
    IF incidentCount > 0: highPercentage = highCount * 100.0 / incidentCount
    RETURN title, total, category counts and percentage formatted to two decimals
END METHOD

METHOD buildRepeatedSystems() RETURNS String
    result = repeated-systems title
    foundRepeated = false
    FOR i = 0 TO incidentCount - 1
        alreadyCounted = false
        FOR j = 0 TO i - 1
            IF affectedSystems[i] equals affectedSystems[j] ignoring case
                alreadyCounted = true
                BREAK
        END FOR
        IF NOT alreadyCounted
            systemCount = 0
            FOR j = 0 TO incidentCount - 1
                IF names at i and j match ignoring case: increment systemCount
            END FOR
            IF systemCount >= 2
                APPEND first stored spelling and systemCount to result
                foundRepeated = true
            END IF
        END IF
    END FOR
    IF NOT foundRepeated: APPEND no repeated systems to result
    RETURN result
END METHOD
```

## File operations

```text
METHOD writeTextFile(fileName, content) RETURNS boolean
    target = path(fileName)
    temporary = path(fileName + ".tmp")
    TRY
        WRITE content as UTF-8 bytes to temporary
        MOVE temporary to target, replacing target
        RETURN true
    CATCH IOException OR SecurityException
        PRINT filename and error
        RETURN false
    END TRY
END METHOD

METHOD saveIncidents() RETURNS boolean
    content = empty String
    FOR i = 0 TO incidentCount - 1
        APPEND ID, system, type, date, impact, urgency, category
            separated by pipes and followed by newline to content
    END FOR
    IF writeTextFile(DATA_FILE, content)
        hasUnsavedChanges = false
        PRINT saved count and filename
        RETURN true
    RETURN false
END METHOD

METHOD loadIncidents()
    loaded = 0, skipped = 0, corrected = 0, lineNumber = 0
    TRY with auto-closing BufferedReader for DATA_FILE in UTF-8
        WHILE next line exists
            increment lineNumber
            IF first line begins with BOM: REMOVE first character
            IF trimmed line is empty: CONTINUE to next line
            fields = SPLIT line on literal pipe, keeping trailing empty fields
            TRY
                IF field count != 7: THROW row error
                TRIM each field
                IF invalid ID, system, type or date: THROW row error
                impact = PARSE_INTEGER(fields[4])
                urgency = PARSE_INTEGER(fields[5])
                IF either level outside 1 to 3: THROW row error
                savedRisk = UPPERCASE_ROOT(fields[6])
                IF savedRisk not LOW, MEDIUM or HIGH: THROW row error
                IF findIncidentIndex(fields[0]) != -1: THROW duplicate row error
                IF incidentCount = MAX_INCIDENTS: THROW storage-full row error
                calculatedRisk = classifyRisk(impact, urgency)
                IF savedRisk != calculatedRisk
                    increment corrected
                    PRINT corrected line number and category
                CALL storeIncident(fields[0], fields[1], fields[2], fields[3], impact, urgency)
                increment loaded
            CATCH IllegalArgumentException, including NumberFormatException
                increment skipped
                PRINT skipped line number and reason
            END TRY
        END WHILE
    CATCH IOException OR SecurityException
        PRINT read error and retention of existing/already imported records
    END TRY
    PRINT loaded, skipped and corrected totals
END METHOD

METHOD generateSummaryReport()
    report = title, course reference, provisional rule explanation,
        buildStatistics(), buildRepeatedSystems(), and details heading
    IF incidentCount = 0: APPEND no incidents recorded
    FOR i = 0 TO incidentCount - 1
        APPEND formatIncident(i) to report
    END FOR
    PRINT report
    IF writeTextFile(REPORT_FILE, report): PRINT report written
END METHOD
```
