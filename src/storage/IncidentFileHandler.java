
package storage;

import model.RescueIncident;
import enums.*;
import model.RescueTeam;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class IncidentFileHandler {

    private static final String CSV_HEADER =
            "IncidentID,AnimalType,Condition,Location,AnimalCount,ImmediateDanger,EnvironmentRisk,Priority,Status,AssignedTeam,SpecialRequirements,ReporterContact";

    public void saveIncidents(List<RescueIncident> incidents, String filePath) throws IOException {

        File file = new File(filePath);
        File parentFolder = file.getParentFile();

        if (parentFolder != null && !parentFolder.exists()) {
            if (!parentFolder.mkdirs()) {
                throw new IOException("Could not create data folder.");
            }
        }

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(file))) {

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
    }
    private String escapeCSV(String value) {
        if (value == null) {
            return "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
    public List<RescueIncident> loadIncidents(String filePath,List<RescueTeam> teams) throws IOException {

        List<RescueIncident> incidents = new ArrayList<>();

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(filePath))) {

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

                // Validate every column before creating the incident
                validateCSVRow(values, lineNumber);

                String incidentId = values.get(0);
                AnimalType animalType = AnimalType.valueOf(values.get(1));
                IncidentCondition condition =
                        IncidentCondition.valueOf(values.get(2));
                String location = values.get(3);
                int animalCount = Integer.parseInt(values.get(4));
                boolean immediateDanger =
                        Boolean.parseBoolean(values.get(5));
                EnvironmentRisk environmentRisk =
                        EnvironmentRisk.valueOf(values.get(6));
                Priority priority = Priority.valueOf(values.get(7));
                IncidentStatus status =
                        IncidentStatus.valueOf(values.get(8));
                String assignedTeamId = values.get(9);
                String savedRequirements = values.get(10);
                List<String> specialRequirements;

                if (savedRequirements.isEmpty()) {
                    specialRequirements = new ArrayList<>();
                } else {
                    specialRequirements =
                            List.of(savedRequirements.split("\\|", -1));
                }
                String reporterContact = values.get(11);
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

                // Team reconnection will be implemented later
                if (!assignedTeamId.isEmpty()) {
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
                incidents.add(incident);
            }
        }

        return incidents;
    }
    private void validateCSVRow(List<String> values, int lineNumber) throws IOException {

        if (values.size() != 12) {
            throw new IOException(
                    "Invalid number of columns at line " + lineNumber
            );
        }

        String incidentId = values.get(0);

        if (incidentId == null || incidentId.isBlank()) {
            throw new IOException(
                    "Missing incident ID at line " + lineNumber
            );
        }

        try {
            AnimalType.valueOf(values.get(1));
        } catch (IllegalArgumentException e) {
            throw new IOException(
                    "Invalid animal type for incident: " + incidentId, e
            );
        }

        try {
            IncidentCondition.valueOf(values.get(2));
        } catch (IllegalArgumentException e) {
            throw new IOException(
                    "Invalid condition for incident: " + incidentId, e
            );
        }
        if (values.get(3).isBlank()) {
            throw new IOException(
                    "Missing location for incident: " + incidentId
            );
        }
        try {
            int count = Integer.parseInt(values.get(4));
            if (count <= 0) {
                throw new IOException(
                        "Animal count must be positive for incident: "
                                + incidentId
                );
            }
        } catch (NumberFormatException e) {
            throw new IOException(
                    "Invalid animal count for incident: " + incidentId, e
            );
        }
        String dangerValue = values.get(5);
        if (!dangerValue.equalsIgnoreCase("true") &&
                !dangerValue.equalsIgnoreCase("false")) {

            throw new IOException(
                    "Invalid immediate danger value for incident: "
                            + incidentId
            );
        }
        try {
            EnvironmentRisk.valueOf(values.get(6));
        } catch (IllegalArgumentException e) {
            throw new IOException(
                    "Invalid environment risk for incident: "
                            + incidentId, e
            );
        }
        try {
            Priority.valueOf(values.get(7));
        } catch (IllegalArgumentException e) {
            throw new IOException(
                    "Invalid priority for incident: " + incidentId, e
            );
        }
        try {
            IncidentStatus.valueOf(values.get(8));
        } catch (IllegalArgumentException e) {
            throw new IOException(
                    "Invalid status for incident: " + incidentId, e
            );
        }
        String assignedTeamId = values.get(9);
        IncidentStatus status = IncidentStatus.valueOf(values.get(8));

        if (status == IncidentStatus.PENDING_ASSIGNMENT &&
                !assignedTeamId.isEmpty()) {
            throw new IOException(
                    "Pending incident cannot have an assigned team: "
                            + incidentId
            );
        }
        if (status != IncidentStatus.PENDING_ASSIGNMENT &&
                assignedTeamId.isBlank()) {
            throw new IOException(
                    "Missing assigned team for incident: " + incidentId
            );
        }
        String requirements = values.get(10);

        if (!requirements.isEmpty()) {
            for (String requirement : requirements.split("\\|", -1)) {
                if (requirement.isBlank()) {
                    throw new IOException(
                            "Invalid special requirements for incident: "
                                    + incidentId
                    );
                }
            }
        }
        if (values.get(11).isBlank()) {
            throw new IOException(
                    "Missing reporter contact for incident: " + incidentId
            );
        }
    }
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
