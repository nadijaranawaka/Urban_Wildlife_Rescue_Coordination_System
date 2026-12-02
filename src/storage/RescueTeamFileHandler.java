package storage;

import console.InputValidator;
import enums.AnimalType;
import enums.TeamStatus;
import model.RescueTeam;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class RescueTeamFileHandler {

    private static final Logger logger =
            Logger.getLogger(RescueTeamFileHandler.class.getName());

    private static final String CSV_HEADER =
            "TeamID,Members,AnimalCategories,RescueSkills,Equipment,Availability,MaxIncidents,CurrentWorkload,OperatingArea";

    // Save rescue teams to the CSV file
    public void saveTeams(List<RescueTeam> teams, String filePath)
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

            for (RescueTeam team : teams) {

                String members = String.join("|", team.getTeamMembers());

                List<String> categories = new ArrayList<>();

                for (AnimalType animal : team.getAnimalCategories()) {
                    categories.add(animal.name());
                }

                String animalCategories = String.join("|", categories);
                String skills = String.join("|", team.getRescueSkills());
                String equipment = String.join("|", team.getEquipment());

                String row = String.join(",",
                        escapeCSV(team.getTeamId()),
                        escapeCSV(members),
                        escapeCSV(animalCategories),
                        escapeCSV(skills),
                        escapeCSV(equipment),
                        escapeCSV(team.getStoredAvailability().toString()),
                        String.valueOf(team.getMaxIncidents()),
                        String.valueOf(team.getCurrentWorkload()),
                        escapeCSV(team.getOperatingArea())
                );

                writer.write(row);
                writer.newLine();
            }
        }

        logger.info("Rescue teams saved successfully. Total: " + teams.size());
    }

    // Load rescue teams from the CSV file
    public List<RescueTeam> loadTeams(String filePath) throws IOException {

        List<RescueTeam> teams = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {

            String header = reader.readLine();

            if (!CSV_HEADER.equals(header)) {
                throw new IOException("Invalid rescue team CSV header.");
            }

            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {

                lineNumber++;

                if (line.isBlank()) {
                    continue;
                }

                List<String> values = parseCSVLine(line);

                if (values.size() != 9) {
                    throw new IOException(
                            "Invalid number of columns at line " + lineNumber
                    );
                }

                RescueTeam team = createTeamFromRow(values, lineNumber);

                teams.add(team);
            }
        }

        logger.info("Rescue teams loaded successfully. Total: " + teams.size());

        return teams;
    }

    // Validate CSV values using shared validation methods
    private RescueTeam createTeamFromRow(
            List<String> values, int lineNumber) throws IOException {

        String teamId = values.get(0).trim();

        if (teamId.isEmpty()) {
            throw new IOException(
                    "Missing team ID at line " + lineNumber
            );
        }

        String field = "team ID";

        try {

            teamId = InputValidator.validateTeamId(teamId);

            field = "team members";

            List<String> members = InputValidator.validateTeamMembers(
                    List.of(values.get(1).split("\\|", -1))
            );

            field = "animal categories";

            List<AnimalType> animalCategories = new ArrayList<>();

            for (String animal : values.get(2).split("\\|", -1)) {
                animalCategories.add(
                        InputValidator.validateEnum(animal, AnimalType.class)
                );
            }

            animalCategories =
                    InputValidator.validateAnimalCategories(animalCategories);

            field = "rescue skills";

            List<String> skills = InputValidator.validateSkills(
                    List.of(values.get(3).split("\\|", -1))
            );

            field = "equipment";

            List<String> equipment = new ArrayList<>();

            if (!values.get(4).isBlank()) {
                equipment = InputValidator.validateRequirements(
                        List.of(values.get(4).split("\\|", -1))
                );
            }

            field = "availability";

            TeamStatus availability = InputValidator.validateEnum(
                    values.get(5), TeamStatus.class
            );

            if (availability == TeamStatus.ASSIGNED) {
                throw new IllegalArgumentException(
                        "Assigned status is determined automatically."
                );
            }

            field = "maximum capacity";

            int maxIncidents = InputValidator.validatePositiveInt(
                    Integer.parseInt(values.get(6).trim())
            );

            field = "current workload";

            int currentWorkload = Integer.parseInt(values.get(7).trim());

            field = "district";

            String operatingArea =
                    InputValidator.validateDistrict(values.get(8));

            field = "workload or capacity";

            // The model validates the relationship between workload and capacity
            return new RescueTeam(
                    teamId,
                    members,
                    animalCategories,
                    skills,
                    equipment,
                    availability,
                    maxIncidents,
                    currentWorkload,
                    operatingArea
            );

        } catch (IllegalArgumentException e) {

            throw new IOException(
                    "Invalid " + field + " for team: " + teamId, e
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