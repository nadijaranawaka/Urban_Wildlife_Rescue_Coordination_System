package storage;

import enums.AnimalType;
import enums.TeamStatus;
import model.RescueTeam;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.List;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;

public class RescueTeamFileHandler {

    public void saveTeams(List<RescueTeam> teams, String filePath) throws IOException {
        File file = new File(filePath);

        File parentFolder = file.getParentFile();

        if (parentFolder != null && !parentFolder.exists()) {
            if (!parentFolder.mkdirs()) {
                throw new IOException("Could not create data folder.");
            }
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(
                    "TeamID,Members,AnimalCategories,RescueSkills,Equipment,Availability,MaxIncidents,CurrentWorkload,OperatingArea"
            );
            writer.newLine();
            for (RescueTeam team : teams) {
                String members = String.join("|", team.getTeamMembers());
                String animalCategories = team.getAnimalCategories()
                        .stream()
                        .map(Enum::name)
                        .collect(java.util.stream.Collectors.joining("|"));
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
    }
    private String escapeCSV(String value) {
        if (value == null) {
            return "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
    public List<RescueTeam> loadTeams(String filePath) throws IOException {
        List<RescueTeam> teams = new ArrayList<>();
        try (BufferedReader reader =
                     new BufferedReader(new FileReader(filePath))) {
            String header = reader.readLine();
            String expectedHeader =
                    "TeamID,Members,AnimalCategories,RescueSkills,Equipment,Availability,MaxIncidents,CurrentWorkload,OperatingArea";
            if (!expectedHeader.equals(header)) {
                throw new IOException("Invalid rescue team CSV header.");
            }
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                List<String> values = parseCSVLine(line);
                validateCSVRow(values);

                if (values.size() != 9) {
                    throw new IOException("Invalid team CSV row. Expected 9 columns, found " + values.size()
                    );
                }

                String teamId = values.get(0);
                List<String> members = List.of(values.get(1).split("\\|"));
                List<AnimalType> animalCategories = new ArrayList<>();
                for (String animal : values.get(2).split("\\|")) {
                    animalCategories.add(AnimalType.valueOf(animal));
                }
                List<String> skills = List.of(values.get(3).split("\\|"));
                List<String> equipment = values.get(4).isBlank() ? new ArrayList<>() : List.of(values.get(4).split("\\|"));
                TeamStatus availability = TeamStatus.valueOf(values.get(5));
                int maxIncidents = Integer.parseInt(values.get(6));
                int currentWorkload = Integer.parseInt(values.get(7));
                String operatingArea = values.get(8);

                RescueTeam team = new RescueTeam(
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
                teams.add(team);
            }
        }
        return teams;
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
    private void validateCSVRow(List<String> values) throws IOException {

        if (values.size() != 9) {
            throw new IOException("Invalid rescue team CSV column count.");
        }
        if (values.get(8).isBlank()) {
            throw new IOException("Missing operating area for team: " + values.get(0));
        }

        String teamId = values.get(0);

        if (teamId.isBlank()) {
            throw new IOException("Team ID cannot be empty.");
        }

        // Validate list fields
        for (int column : new int[]{1, 2, 3, 4}) {
            if (column == 4 && values.get(column).isBlank()) {
                continue;
            }
            if (values.get(column).isBlank()) {
                throw new IOException(
                        "Missing team information for: " + teamId
                );
            }

            for (String item : values.get(column).split("\\|", -1)) {
                if (item.isBlank()) {
                    throw new IOException(
                            "Invalid list value for team: " + teamId
                    );
                }
            }
        }

        // Validate animal categories
        try {
            for (String animal : values.get(2).split("\\|")) {
                AnimalType.valueOf(animal);
            }
        } catch (IllegalArgumentException e) {
            throw new IOException(
                    "Invalid animal category for team: " + teamId, e
            );
        }

        // Validate availability
        try {
            TeamStatus availability = TeamStatus.valueOf(values.get(5));
            if (availability == TeamStatus.ASSIGNED) {
                throw new IllegalArgumentException(
                        "Assigned status is determined automatically.");
            }

        } catch (IllegalArgumentException e) {
            throw new IOException(
                    "Invalid availability for team: " + teamId, e
            );
        }

        // Validate workload and capacity
        try {
            int maxIncidents = Integer.parseInt(values.get(6));
            int workload = Integer.parseInt(values.get(7));

            if (maxIncidents <= 0 || workload < 0 ||
                    workload > maxIncidents) {
                throw new IOException(
                        "Invalid workload or capacity for team: " + teamId
                );
            }

        } catch (NumberFormatException e) {
            throw new IOException(
                    "Invalid numeric value for team: " + teamId, e
            );
        }
    }
}