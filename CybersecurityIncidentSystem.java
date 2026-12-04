import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * CSS3100 - Problem 27: Cybersecurity Incident Log and Risk Classification System.
 * Educational project developed with AI assistance; see README.md.
 */
public class CybersecurityIncidentSystem {
    // These thresholds are PROJECT ASSUMPTIONS, not lecturer-confirmed rules.
    static final int LOW_MAX_SCORE = 3;
    static final int MEDIUM_MAX_SCORE = 4;
    static final int MAX_INCIDENTS = 100;
    static final String DATA_FILE = "incidents.txt";
    static final String REPORT_FILE = "summary_report.txt";

    // The same index in all seven arrays describes ONE incident.
    static String[] incidentIds = new String[MAX_INCIDENTS];
    static String[] affectedSystems = new String[MAX_INCIDENTS];
    static String[] incidentTypes = new String[MAX_INCIDENTS];
    static String[] incidentDates = new String[MAX_INCIDENTS];
    static int[] impactLevels = new int[MAX_INCIDENTS];
    static int[] urgencyLevels = new int[MAX_INCIDENTS];
    static String[] riskCategories = new String[MAX_INCIDENTS];
    static int incidentCount = 0;
    static boolean hasUnsavedChanges = false;

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        System.out.println("Cybersecurity Incident Log and Risk Classification System");
        System.out.println("CSS3100 | Problem 27");
        System.out.println("Educational simulation. Risk rules are provisional.");
        System.out.println("Starting empty. Choose 7 to load saved examples or records.");
        System.out.println("Data folder: " + Paths.get("").toAbsolutePath());
        try {
            int choice;
            do {
                displayMenu();
                choice = readInt(input, "Choose an option: ", 0, 8);
                switch (choice) {
                    case 1:
                        addIncident(input);
                        break;
                    case 2:
                        displayAllIncidents();
                        break;
                    case 3:
                        searchIncident(input);
                        break;
                    case 4:
                        System.out.print(buildStatistics());
                        break;
                    case 5:
                        System.out.print(buildRepeatedSystems());
                        break;
                    case 6:
                        saveIncidents();
                        break;
                    case 7:
                        loadIncidents();
                        break;
                    case 8:
                        generateSummaryReport();
                        break;
                    case 0:
                        if (hasUnsavedChanges
                                && readInt(input, "Save session before exit? (1=yes, 0=no): ", 0, 1) == 1) {
                            if (!saveIncidents()) {
                                System.out.println("Save failed. Returning to the menu.");
                                choice = -1;
                            }
                        }
                        break;
                    default:
                        System.out.println("Invalid menu option.");
                }
            } while (choice != 0);
            System.out.println("Goodbye.");
        } catch (NoSuchElementException e) {
            // An ended input stream must not cause an infinite prompt loop.
            System.out.println("\nConsole input ended. Incomplete incident was not stored.");
            if (hasUnsavedChanges) {
                System.out.println("Unsaved session changes were not written to disk.");
            }
        } finally {
            input.close();
        }
    }

    static void displayMenu() {
        System.out.println("\n1. Add New Incident");
        System.out.println("2. Display All Incidents");
        System.out.println("3. Search Incident by ID");
        System.out.println("4. Display Risk Statistics");
        System.out.println("5. Identify Systems with Repeated Incidents");
        System.out.println("6. Save Incidents to File");
        System.out.println("7. Load Incidents from File");
        System.out.println("8. Generate Summary Report");
        System.out.println("0. Exit");
    }

    static String readLine(Scanner input, String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    static int readInt(Scanner input, String prompt, int minimum, int maximum) {
        while (true) {
            try {
                int value = Integer.parseInt(readLine(input, prompt));
                if (value >= minimum && value <= maximum) {
                    return value;
                }
                System.out.println("Enter a whole number from " + minimum + " to " + maximum + ".");
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Enter a whole number.");
            }
        }
    }

    static boolean isValidText(String text) {
        if (text.length() == 0 || text.length() > 80 || text.contains("|")) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            if (Character.isISOControl(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    static String readText(Scanner input, String prompt) {
        while (true) {
            String text = readLine(input, prompt);
            if (isValidText(text)) {
                return text;
            }
            System.out.println("Enter 1-80 printable characters without the | separator.");
        }
    }

    static boolean isValidId(String id) {
        return id.matches("[A-Za-z0-9_-]{1,20}");
    }

    static boolean isValidDate(String date) {
        if (!date.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
            return false;
        }
        try {
            return LocalDate.parse(date).getYear() >= 1;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    static void addIncident(Scanner input) {
        if (incidentCount == MAX_INCIDENTS) {
            System.out.println("Storage full. Maximum " + MAX_INCIDENTS + " incidents.");
            return;
        }
        String id;
        while (true) {
            id = readLine(input, "Incident ID: ").toUpperCase(Locale.ROOT);
            if (!isValidId(id)) {
                System.out.println("ID must contain 1-20 letters, digits, underscores or hyphens.");
            } else if (findIncidentIndex(id) != -1) {
                System.out.println("Duplicate incident ID. Enter a different ID.");
            } else {
                break;
            }
        }
        String system = readText(input, "Affected system: ");
        String type = readText(input, "Incident type: ");
        String date;
        do {
            date = readLine(input, "Incident date (yyyy-MM-dd): ");
            if (!isValidDate(date)) {
                System.out.println("Invalid date. Use a real date in yyyy-MM-dd (year 0001-9999).");
            }
        } while (!isValidDate(date));
        int impact = readInt(input, "Impact level (1-3): ", 1, 3);
        int urgency = readInt(input, "Urgency level (1-3): ", 1, 3);
        storeIncident(id, system, type, date, impact, urgency);
        System.out.println("Added " + id + ". Risk score: " + calculateRiskScore(impact, urgency)
                + "; Risk category: " + classifyRisk(impact, urgency));
    }

    // Called only after validation, duplicate checking, and capacity checking.
    static void storeIncident(String id, String system, String type, String date, int impact, int urgency) {
        incidentIds[incidentCount] = id.toUpperCase(Locale.ROOT);
        affectedSystems[incidentCount] = system;
        incidentTypes[incidentCount] = type;
        incidentDates[incidentCount] = date;
        impactLevels[incidentCount] = impact;
        urgencyLevels[incidentCount] = urgency;
        riskCategories[incidentCount] = classifyRisk(impact, urgency);
        incidentCount++;
        hasUnsavedChanges = true;
    }

    static int findIncidentIndex(String id) {
        for (int i = 0; i < incidentCount; i++) {
            if (incidentIds[i].equalsIgnoreCase(id)) {
                return i;
            }
        }
        return -1;
    }

    static int calculateRiskScore(int impact, int urgency) {
        return impact + urgency;
    }

    // Call with validated values 1-3. Edit these rules when the lecturer confirms them.
    static String classifyRisk(int impact, int urgency) {
        int score = calculateRiskScore(impact, urgency);
        if (score <= LOW_MAX_SCORE) {
            return "LOW";
        } else if (score <= MEDIUM_MAX_SCORE) {
            return "MEDIUM";
        } else {
            return "HIGH";
        }
    }

    static String formatIncident(int index) {
        return "Incident ID: " + incidentIds[index]
                + "\nAffected System: " + affectedSystems[index]
                + "\nIncident Type: " + incidentTypes[index]
                + "\nDate: " + incidentDates[index]
                + "\nImpact: " + impactLevels[index]
                + "\nUrgency: " + urgencyLevels[index]
                + "\nRisk Score: " + calculateRiskScore(impactLevels[index], urgencyLevels[index])
                + "\nRisk Category: " + riskCategories[index] + "\n\n";
    }

    static void displayAllIncidents() {
        if (incidentCount == 0) {
            System.out.println("No incidents recorded.");
            return;
        }
        for (int i = 0; i < incidentCount; i++) {
            System.out.print(formatIncident(i));
        }
    }

    static void searchIncident(Scanner input) {
        String id = readLine(input, "Search incident ID: ");
        int index = findIncidentIndex(id);
        if (index == -1) {
            System.out.println("Incident not found: " + id);
        } else {
            System.out.print(formatIncident(index));
        }
    }

    static String buildStatistics() {
        int lowCount = 0;
        int mediumCount = 0;
        int highCount = 0;
        for (int i = 0; i < incidentCount; i++) {
            switch (riskCategories[i]) {
                case "LOW":
                    lowCount++;
                    break;
                case "MEDIUM":
                    mediumCount++;
                    break;
                case "HIGH":
                    highCount++;
                    break;
                default:
                    break;
            }
        }
        double highPercentage = 0.0;
        if (incidentCount > 0) {
            highPercentage = highCount * 100.0 / incidentCount;
        }
        return "RISK STATISTICS\nTotal incidents: " + incidentCount
                + "\nLOW: " + lowCount + "\nMEDIUM: " + mediumCount + "\nHIGH: " + highCount
                + "\nHIGH-risk percentage: " + String.format(Locale.ROOT, "%.2f%%", highPercentage) + "\n";
    }

    static String buildRepeatedSystems() {
        String result = "SYSTEMS WITH REPEATED INCIDENTS\n";
        boolean foundRepeated = false;
        for (int i = 0; i < incidentCount; i++) {
            boolean alreadyCounted = false;
            for (int j = 0; j < i; j++) {
                if (affectedSystems[i].equalsIgnoreCase(affectedSystems[j])) {
                    alreadyCounted = true;
                    break;
                }
            }
            if (!alreadyCounted) {
                int systemCount = 0;
                for (int j = 0; j < incidentCount; j++) {
                    if (affectedSystems[i].equalsIgnoreCase(affectedSystems[j])) {
                        systemCount++;
                    }
                }
                if (systemCount >= 2) {
                    result += affectedSystems[i] + ": " + systemCount + " incidents\n";
                    foundRepeated = true;
                }
            }
        }
        if (!foundRepeated) {
            result += "No systems with repeated incidents.\n";
        }
        return result;
    }

    // Write a temporary file first so a write error does not truncate the old file.
    // This is basic local-file handling, not a database or a crash-proof transaction.
    static boolean writeTextFile(String fileName, String content) {
        Path target = Paths.get(fileName);
        Path temporary = Paths.get(fileName + ".tmp");
        try {
            Files.write(temporary, content.getBytes(StandardCharsets.UTF_8));
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException | SecurityException e) {
            System.out.println("Could not write " + fileName + ": " + e.getMessage());
            return false;
        }
    }

    static boolean saveIncidents() {
        String content = "";
        for (int i = 0; i < incidentCount; i++) {
            content += incidentIds[i] + "|" + affectedSystems[i] + "|" + incidentTypes[i]
                    + "|" + incidentDates[i] + "|" + impactLevels[i] + "|" + urgencyLevels[i]
                    + "|" + riskCategories[i] + "\n";
        }
        if (writeTextFile(DATA_FILE, content)) {
            hasUnsavedChanges = false;
            System.out.println("Saved " + incidentCount + " incident(s) to " + DATA_FILE + ".");
            return true;
        }
        return false;
    }

    static void loadIncidents() {
        int loaded = 0;
        int skipped = 0;
        int corrected = 0;
        int lineNumber = 0;
        // try-with-resources closes the reader even when an exception occurs.
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(DATA_FILE), StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 && line.startsWith("\uFEFF")) {
                    line = line.substring(1); // Accept UTF-8 files saved with a BOM.
                }
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] fields = line.split("\\|", -1);
                try {
                    if (fields.length != 7) {
                        throw new IllegalArgumentException("expected 7 pipe-separated fields");
                    }
                    for (int i = 0; i < fields.length; i++) {
                        fields[i] = fields[i].trim();
                    }
                    if (!isValidId(fields[0]) || !isValidText(fields[1]) || !isValidText(fields[2])
                            || !isValidDate(fields[3])) {
                        throw new IllegalArgumentException("invalid ID, system, type or date");
                    }
                    int impact = Integer.parseInt(fields[4]);
                    int urgency = Integer.parseInt(fields[5]);
                    if (impact < 1 || impact > 3 || urgency < 1 || urgency > 3) {
                        throw new IllegalArgumentException("impact and urgency must be 1-3");
                    }
                    String savedRisk = fields[6].toUpperCase(Locale.ROOT);
                    if (!savedRisk.equals("LOW") && !savedRisk.equals("MEDIUM") && !savedRisk.equals("HIGH")) {
                        throw new IllegalArgumentException("unknown risk category");
                    }
                    if (findIncidentIndex(fields[0]) != -1) {
                        throw new IllegalArgumentException("duplicate incident ID " + fields[0]);
                    }
                    if (incidentCount == MAX_INCIDENTS) {
                        throw new IllegalArgumentException("storage full");
                    }
                    String calculatedRisk = classifyRisk(impact, urgency);
                    if (!savedRisk.equals(calculatedRisk)) {
                        corrected++;
                        System.out.println("Line " + lineNumber + ": risk recalculated as " + calculatedRisk + ".");
                    }
                    storeIncident(fields[0], fields[1], fields[2], fields[3], impact, urgency);
                    loaded++;
                } catch (IllegalArgumentException e) {
                    // NumberFormatException is also an IllegalArgumentException.
                    skipped++;
                    System.out.println("Skipped line " + lineNumber + ": " + e.getMessage());
                }
            }
        } catch (IOException | SecurityException e) {
            System.out.println("Could not read " + DATA_FILE + ": " + e.getMessage());
            System.out.println("Existing records and any rows already loaded are retained.");
        }
        System.out.println("Load result: " + loaded + " loaded, " + skipped + " skipped, "
                + corrected + " risk label(s) corrected.");
    }

    static void generateSummaryReport() {
        String report = "CYBERSECURITY INCIDENT SUMMARY REPORT\n"
                + "CSS3100 | Problem 27\n"
                + "Educational simulation; risk rules are provisional project assumptions.\n"
                + "Risk score = impact + urgency (each 1-3). LOW <= " + LOW_MAX_SCORE
                + "; MEDIUM <= " + MEDIUM_MAX_SCORE + "; otherwise HIGH.\n\n"
                + buildStatistics() + "\n" + buildRepeatedSystems() + "\nINCIDENT DETAILS\n";
        if (incidentCount == 0) {
            report += "No incidents recorded.\n";
        }
        for (int i = 0; i < incidentCount; i++) {
            report += formatIncident(i);
        }
        System.out.print(report);
        if (writeTextFile(REPORT_FILE, report)) {
            System.out.println("Summary report written to " + REPORT_FILE + ".");
        }
    }
}
