import enums.*;
import model.RescueIncident;
import model.RescueTeam;
import service.IncidentService;
import service.RescueTeamService;
import service.AssignmentService;
import storage.IncidentFileHandler;
import storage.RescueTeamFileHandler;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        // Initialize services
        IncidentService incidentService = new IncidentService();
        RescueTeamService teamService = new RescueTeamService();

        AssignmentService assignmentService = new AssignmentService(incidentService, teamService);

        // Initialize file handlers
        IncidentFileHandler incidentFileHandler = new IncidentFileHandler();
        RescueTeamFileHandler teamFileHandler = new RescueTeamFileHandler();

        // CSV file paths
        String incidentPath = "data/incidents.csv";
        String teamPath = "data/teams.csv";

        System.out.println("=== Wildlife Rescue Coordination System ===");

        try {

            // STEP 1: Load rescue teams first
            File teamFile = new File(teamPath);

            if (teamFile.exists()) {

                List<RescueTeam> loadedTeams = teamFileHandler.loadTeams(teamPath);

                teamService.loadTeams(loadedTeams);

                System.out.println("Rescue teams loaded successfully.");

            } else {

                System.out.println("No saved rescue teams found.");

            }

            // STEP 2: Load incidents
            File incidentFile = new File(incidentPath);

            if (incidentFile.exists()) {

                List<RescueIncident> loadedIncidents = incidentFileHandler.loadIncidents(incidentPath, teamService.getAllTeams());

                incidentService.loadIncidents(loadedIncidents);

                System.out.println("Incidents loaded successfully.");

            } else {

                System.out.println("No saved incidents found.");

            }

            // STEP 3: Display restored data
            System.out.println("\n--- Application Data ---");

            System.out.println("Total Rescue Teams: " + teamService.getAllTeams().size());

            System.out.println("Total Incidents: " + incidentService.getIncidentCount());

            // Display incident details
            for (RescueIncident incident : incidentService.getAllIncidents()) {

                System.out.println("\nIncident ID: " + incident.getIncidentId());

                System.out.println("Status: " + incident.getStatus());

                if (incident.getAssignedTeam() != null) {

                    System.out.println("Assigned Team: " + incident.getAssignedTeam().getTeamId());

                } else {

                    System.out.println("Assigned Team: None");

                }
            }

            System.out.println("\nApplication started successfully.");
            Scanner scanner = new Scanner(System.in);
            int choice;

            do {
                System.out.println("\n===== MAIN MENU =====");
                System.out.println("1. Report Incident");
                System.out.println("2. View Incidents");
                System.out.println("3. Register Rescue Team");
                System.out.println("4. View Rescue Teams");
                System.out.println("5. Find and Assign Team");
                System.out.println("6. Update Incident Status");
                System.out.println("7. Generate Report");
                System.out.println("8. Save and Exit");
                System.out.print("Enter your choice: ");

                try {
                    choice = Integer.parseInt(scanner.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input. Please enter a number.");
                    choice = 0;
                }

                switch (choice) {

                    case 1:
                        System.out.println("\n--- Report New Incident ---");
                        try {
                            System.out.print("Animal Type (BIRD/MAMMAL/REPTILE): ");
                            AnimalType animalType = AnimalType.valueOf(
                                    scanner.nextLine().trim().toUpperCase());

                            System.out.print("Condition (INJURED/TRAPPED/DISPLACED/ABANDONED): ");
                            IncidentCondition condition = IncidentCondition.valueOf(
                                    scanner.nextLine().trim().toUpperCase());

                            System.out.print("Location: ");
                            String location = scanner.nextLine();

                            System.out.print("Number of Animals: ");
                            int animalCount = Integer.parseInt(scanner.nextLine());

                            System.out.print("Immediate Danger (true/false): ");
                            String dangerInput = scanner.nextLine().trim();
                            if (!dangerInput.equalsIgnoreCase("true") &&
                                    !dangerInput.equalsIgnoreCase("false")) {
                                throw new IllegalArgumentException("Enter true or false.");
                            }
                            boolean immediateDanger = Boolean.parseBoolean(dangerInput);

                            System.out.print("Environmental Risk (LOW/MEDIUM/HIGH): ");
                            EnvironmentRisk environmentRisk = EnvironmentRisk.valueOf(
                                    scanner.nextLine().trim().toUpperCase());

                            System.out.print("Special Requirements (separate with commas, or leave empty): ");
                            String requirementsInput = scanner.nextLine();

                            List<String> requirements = new ArrayList<>();
                            if (!requirementsInput.isBlank()) {
                                for (String requirement : requirementsInput.split(",")) {
                                    if (!requirement.isBlank()) {
                                        requirements.add(requirement.trim());
                                    }
                                }
                            }

                            System.out.print("Reporter Contact: ");
                            String contact = scanner.nextLine();

                            RescueIncident newIncident = incidentService.createIncident(
                                    animalType, condition, location, animalCount,
                                    immediateDanger, environmentRisk, requirements, contact
                            );

                            System.out.println("\nIncident reported successfully!");
                            System.out.println(newIncident);

                        } catch (IllegalArgumentException e) {
                            System.out.println("Invalid incident details: " + e.getMessage());
                        }
                        break;

                    case 2:
                        System.out.println("\n--- Reported Incidents ---");

                        if (incidentService.getAllIncidents().isEmpty()) {
                            System.out.println("No incidents found.");
                        } else {
                            for (RescueIncident incident : incidentService.getAllIncidents()) {
                                System.out.println(incident);
                            }
                        }
                        break;
                    case 3:
                        System.out.println("\n--- Register Rescue Team ---");

                        try {
                            System.out.print("Team ID: ");
                            String teamId = scanner.nextLine().trim().toUpperCase();

                            System.out.print("Team Members (separate with commas): ");
                            List<String> members = new ArrayList<>();
                            for (String member : scanner.nextLine().split(",")) {
                                if (!member.isBlank()) {
                                    members.add(member.trim());
                                }
                            }

                            System.out.print("Animal Categories (BIRD/MAMMAL/REPTILE, separate with commas): ");
                            List<AnimalType> categories = new ArrayList<>();
                            for (String category : scanner.nextLine().split(",")) {
                                if (!category.isBlank()) {
                                    categories.add(AnimalType.valueOf(category.trim().toUpperCase()));
                                }
                            }

                            System.out.print("Rescue Skills (separate with commas): ");
                            List<String> skills = new ArrayList<>();
                            for (String skill : scanner.nextLine().split(",")) {
                                if (!skill.isBlank()) {
                                    skills.add(skill.trim());
                                }
                            }

                            System.out.print("Equipment (separate with commas): ");
                            List<String> equipment = new ArrayList<>();
                            for (String item : scanner.nextLine().split(",")) {
                                if (!item.isBlank()) {
                                    equipment.add(item.trim());
                                }
                            }

                            System.out.print("Availability (AVAILABLE/UNAVAILABLE): ");
                            TeamStatus availability = TeamStatus.valueOf(
                                    scanner.nextLine().trim().toUpperCase());

                            System.out.print("Maximum Incidents: ");
                            int maxIncidents = Integer.parseInt(scanner.nextLine());

                            RescueTeam newTeam = teamService.createRescueTeam(
                                    teamId, members, categories, skills, equipment,
                                    availability, maxIncidents, 0
                            );

                            System.out.println("\nRescue team registered successfully!");
                            System.out.println(newTeam);

                        } catch (IllegalArgumentException | IllegalStateException e) {
                            System.out.println("Registration failed: " + e.getMessage());
                        }
                        break;
                    case 4:
                        System.out.println("\n--- Registered Rescue Teams ---");

                        if (teamService.getAllTeams().isEmpty()) {
                            System.out.println("No rescue teams found.");
                        } else {
                            for (RescueTeam team : teamService.getAllTeams()) {
                                System.out.println(team);
                            }
                        }
                        break;

                    case 5:
                        System.out.println("\n--- Find and Assign Rescue Team ---");

                        try {
                            System.out.print("Enter Incident ID: ");
                            String incidentId = scanner.nextLine().trim().toUpperCase();

                            RescueIncident incident = incidentService.findIncidentById(incidentId);

                            if (incident == null) {
                                System.out.println("Incident not found.");
                                break;
                            }

                            if (incident.getStatus() != IncidentStatus.PENDING_ASSIGNMENT) {
                                System.out.println("This incident is not pending assignment.");
                                break;
                            }

                            List<RescueTeam> suitableTeams =
                                    assignmentService.findSuitableTeams(incident);

                            if (suitableTeams.isEmpty()) {
                                System.out.println("No suitable rescue teams available.");
                                System.out.println("Incident remains pending assignment.");
                                break;
                            }

                            System.out.println("\nSuitable Rescue Teams:");
                            for (RescueTeam team : suitableTeams) {
                                System.out.println(team);
                            }

                            System.out.print("\nEnter Team ID to assign (or 0 to cancel): ");
                            String teamId = scanner.nextLine().trim();

                            if (teamId.equals("0")) {
                                System.out.println("Assignment cancelled.");
                                break;
                            }

                            assignmentService.assignTeam(incidentId, teamId);

                            System.out.println("Rescue team assigned successfully!");
                            System.out.println(incident);

                        } catch (IllegalArgumentException | IllegalStateException e) {
                            System.out.println("Assignment failed: " + e.getMessage());
                        }
                        break;

                    case 6:
                        System.out.println("\n--- Update Incident Status ---");
                        try {
                            System.out.print("Enter Incident ID: ");
                            String incidentId = scanner.nextLine().trim().toUpperCase();

                            RescueIncident incident = incidentService.findIncidentById(incidentId);
                            if (incident == null) {
                                System.out.println("Incident not found.");
                                break;
                            }

                            System.out.println("Current Status: " + incident.getStatus());
                            System.out.print("New Status (IN_PROGRESS/COMPLETED): ");
                            IncidentStatus newStatus = IncidentStatus.valueOf(
                                    scanner.nextLine().trim().toUpperCase());

                            assignmentService.updateIncidentStatus(incidentId, newStatus);

                            System.out.println("Incident status updated successfully!");
                            System.out.println(incident);
                        } catch (IllegalArgumentException | IllegalStateException e) {
                            System.out.println("Status update failed: " + e.getMessage());
                        }
                        break;
                    case 7:
                        System.out.println("Generate Report selected.");
                        break;
                    case 8:
                        try {
                            incidentFileHandler.saveIncidents(
                                    incidentService.getAllIncidents(), incidentPath);
                            teamFileHandler.saveTeams(
                                    teamService.getAllTeams(), teamPath);
                            System.out.println("Data saved successfully. Goodbye!");
                        } catch (IOException e) {
                            System.out.println("Save failed: " + e.getMessage());
                            choice = 0;
                        }
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }

            } while (choice != 8);

        } catch (IOException | IllegalArgumentException | IllegalStateException e) {
            System.out.println("Startup Error: " + e.getMessage());
            System.out.println("Application stopped to protect saved data.");
            return;

        }

    }
}