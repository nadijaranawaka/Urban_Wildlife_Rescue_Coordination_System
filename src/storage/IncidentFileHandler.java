package storage;

import console.InputValidator;
import model.RescueIncident;
import model.RescueTeam;
import enums.*;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class IncidentFileHandler {

    private static final Logger logger =
            Logger.getLogger(IncidentFileHandler.class.getName());

    private static final String CSV_HEADER =
            "IncidentID,AnimalType,Condition,Location,AnimalCount,ImmediateDanger,EnvironmentRisk,Priority,Status,AssignedTeam,SpecialRequirements,ReporterContact";

    // Save incidents to the CSV file
    public void saveIncidents(List<RescueIncident> incidents, String filePath)
            throws IOException {

        File file = new File(filePath);
        File parentFolder = file.getParentFile();

        if (parentFolder != null && !parentFolder.exists()) {
            if (!parentFolder.mkdirs()) {
                throw new IOException("Could not create data folder.");
            }
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {

            writer.write(CSV_HEADER);
            writer.newLine();

            for (RescueIncident incident : incidents) {

                String requirements =
                        String.join("|", incident.getSpecialRequirements());

                String row = String.join(",",
                        escapeCSV(incident.getIncidentId()),
                        escapeCSV(incident.getAnimalType().toString()),
                        escapeCSV(incident.getCondition().toString()),
                        escapeCSV(incident.getLocation()),
                        String.valueOf(incident.getAnimalCount()),
                        String.valueOf(incident.isImmediateDanger()),
                        escapeCSV(incident.getEnvironmentRisk().toString()),
                        escapeCSV(incident.getPriority().toString()),
                        escapeCSV(incident.getStatus().toString()),
                        escapeCSV(incident.getAssignedTeam() == null
                                ? ""
                                : incident.getAssignedTeam().getTeamId()),
                        escapeCSV(requirements),
                        escapeCSV(incident.getReporterContact())
                );

                writer.write(row);
                writer.newLine();
            }
        }

        logger.info("Incidents saved successfully. Total: " + incidents.size());
    }

    // Load incidents from the CSV file
    public List<RescueIncident> loadIncidents(
            String filePath, List<RescueTeam> teams) throws IOException {

        List<RescueIncident> incidents = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {

            String header = reader.readLine();

            if (!CSV_HEADER.equals(header)) {
                throw new IOException("Invalid incident CSV file header.");
            }

            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {

                lineNumber++;

                if (line.isBlank()) {
                    continue;
                }

                List<String> values = parseCSVLine(line);

                if (values.size() != 12) {
                    throw new IOException(
                            "Invalid number of columns at line " + lineNumber
                    );
                }

                RescueIncident incident = createIncidentFromRow(
                        values, teams, lineNumber
                );

                incidents.add(incident);
            }
        }

        logger.info("Incidents loaded successfully. Total: " + incidents.size());

        return incidents;
    }

    // Validate CSV values using shared validation methods
    private RescueIncident createIncidentFromRow(
            List<String> values,
            List<RescueTeam> teams,
            int lineNumber) throws IOException {

        String incidentId = values.get(0).trim();

        if (incidentId.isEmpty()) {
            throw new IOException(
                    "Missing incident ID at line " + lineNumber
            );
        }

        String field = "animal type";

        try {

            AnimalType animalType = InputValidator.validateEnum(
                    values.get(1), AnimalType.class
            );

            field = "condition";

            IncidentCondition condition = InputValidator.validateEnum(
                    values.get(2), IncidentCondition.class
            );

            field = "district";

            String location = InputValidator.validateDistrict(values.get(3));

            field = "animal count";

            int animalCount = InputValidator.validatePositiveInt(
                    Integer.parseInt(values.get(4).trim())
            );

            field = "immediate danger value";

            boolean immediateDanger =
                    InputValidator.validateBoolean(values.get(5));

            field = "environment risk";

            EnvironmentRisk environmentRisk = InputValidator.validateEnum(
                    values.get(6), EnvironmentRisk.class
            );

            field = "priority";

            Priority priority = InputValidator.validateEnum(
                    values.get(7), Priority.class
            );

            field = "status";

            IncidentStatus status = InputValidator.validateEnum(
                    values.get(8), IncidentStatus.class
            );

            field = "special requirements";

            List<String> specialRequirements = new ArrayList<>();

            if (!values.get(10).isEmpty()) {
                specialRequirements = InputValidator.validateRequirements(
                        List.of(values.get(10).split("\\|", -1))
                );
            }

            field = "reporter contact";

            String reporterContact =
                    InputValidator.validateContactNumber(values.get(11));

            field = "incident details";

            RescueIncident incident = new RescueIncident(
                    incidentId,
                    animalType,
                    condition,
                    location,
                    animalCount,
                    immediateDanger,
                    environmentRisk,
                    specialRequirements,
                    reporterContact
            );

            incident.setPriority(priority);
            incident.setStatus(status);

            String assignedTeamId = values.get(9).trim();

            // Check consistency between incident status and assigned team
            if (status == IncidentStatus.PENDING_ASSIGNMENT
                    && !assignedTeamId.isEmpty()) {

                throw new IOException(
                        "Pending incident cannot have an assigned team: "
                                + incidentId
                );
            }

            if (status != IncidentStatus.PENDING_ASSIGNMENT
                    && assignedTeamId.isEmpty()) {

                throw new IOException(
                        "Missing assigned team for incident: " + incidentId
                );
            }

            if (!assignedTeamId.isEmpty()) {

                field = "assigned team ID";

                assignedTeamId =
                        InputValidator.validateTeamId(assignedTeamId);

                RescueTeam assignedTeam = null;

                for (RescueTeam team : teams) {
                    if (team.getTeamId().equals(assignedTeamId)) {
                        assignedTeam = team;
                        break;
                    }
                }

                if (assignedTeam == null) {
                    throw new IOException(
                            "Assigned team not found for incident: " + incidentId
                    );
                }

                incident.setAssignedTeam(assignedTeam);
            }

            return incident;

        } catch (IllegalArgumentException e) {

            throw new IOException(
                    "Invalid " + field + " for incident: " + incidentId, e
            );
        }
    }

    // Escape quotation marks when writing CSV values
    private String escapeCSV(String value) {

        if (value == null) {
            return "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // Separate CSV columns while handling quoted values
    private List<String> parseCSVLine(String line) throws IOException {

        List<String> values = new ArrayList<>();
        StringBuilder currentValue = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {

            char c = line.charAt(i);

            if (c == '"') {

                if (insideQuotes && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    currentValue.append('"');
                    i++;

                } else {
                    insideQuotes = !insideQuotes;
                }

            } else if (c == ',' && !insideQuotes) {

                values.add(currentValue.toString());
                currentValue.setLength(0);

            } else {
                currentValue.append(c);
            }
        }

        if (insideQuotes) {
            throw new IOException("Unclosed quotation mark in CSV row.");
        }

        values.add(currentValue.toString());

        return values;
    }
}