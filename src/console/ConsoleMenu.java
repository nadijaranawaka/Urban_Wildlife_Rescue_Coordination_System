package console;
import enums.*;
import model.RescueIncident;
import model.RescueTeam;
import service.IncidentService;
import service.ReportService;
import service.RescueTeamService;
import service.AssignmentService;
import storage.IncidentFileHandler;
import storage.RescueTeamFileHandler;
import service.ConcurrentProcessingService;


import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {
    private final Scanner scanner = new Scanner(System.in);
    private final InputValidator inputValidator = new InputValidator(scanner);
    private final IncidentFileHandler incidentFileHandler;
    private final RescueTeamFileHandler teamFileHandler;

    private final String incidentPath = "data/incidents.csv";
    private final String teamPath = "data/teams.csv";
    private final IncidentService incidentService;
    private final RescueTeamService teamService;
    private final AssignmentService assignmentService;

    public ConsoleMenu(IncidentService incidentService,
                       RescueTeamService teamService,
                       AssignmentService assignmentService,
                       IncidentFileHandler incidentFileHandler,
                       RescueTeamFileHandler teamFileHandler) {

        this.incidentService = incidentService;
        this.teamService = teamService;
        this.assignmentService = assignmentService;
        this.incidentFileHandler = incidentFileHandler;
        this.teamFileHandler = teamFileHandler;
    }



    public void start() {
        int choice = 0;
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
                continue;
            }
            switch (choice) {
                case 1:
                    reportIncident();
                    break;
                case 2:
                    viewIncidents();
                    break;
                case 3:
                    registerTeam();
                    break;
                case 4:
                    viewTeams();
                    break;
                case 5:
                    assignTeam();
                    break;
                case 6:
                    updateStatus();
                    break;
                case 7:
                    generateReport();
                    break;
                case 8:
                    if (!saveAndExit()) {
                        choice = 0;
                    }
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } while (choice != 8);
    }

    private void viewIncidents() {
        System.out.println("\n--- Reported Incidents ---");
        if (incidentService.getAllIncidents().isEmpty()) {
            System.out.println("No incidents found.");
        } else {
            for (RescueIncident incident : incidentService.getAllIncidents()) {
                System.out.print(incident);
            }
        }
    }

    private void viewTeams() {
        System.out.println("\n--- Registered Rescue Teams ---");
        if (teamService.getAllTeams().isEmpty()) {
            System.out.println("No rescue teams found.");
        } else {
            for (RescueTeam team : teamService.getAllTeams()) {
                System.out.println(team);
            }
        }
    }

    private void reportIncident() {
        System.out.println("\n--- Report New Incident ---");
        try {
            AnimalType animalType = inputValidator.readEnum("Animal Type (BIRD/MAMMAL/REPTILE): ", AnimalType.class);

            IncidentCondition condition = inputValidator.readEnum("Condition (INJURED/TRAPPED/DISPLACED/ABANDONED): ", IncidentCondition.class);

            String location = inputValidator.readRequiredText("Location: ");

            int animalCount = inputValidator.readPositiveInt("Number of Animals: ");

            boolean immediateDanger = inputValidator.readBoolean("Immediate Danger (true/false): ");

            EnvironmentRisk environmentRisk = inputValidator.readEnum("Environmental Risk (LOW/MEDIUM/HIGH): ", EnvironmentRisk.class);

            List<String> requirements = inputValidator.readRequirements("Available Equipment:\n" +
                    "- Animal Carrier\n" +
                    "- Climbing Equipment\n" +
                    "- Water Rescue Equipment\n" +
                    "- Protective Gloves\n" +
                    "- Rescue Net\n" +
                    "- First Aid Kit\n" +
                    "\n" +
                    "Special Requirements **Required Rescue Equipment** (comma-separated, or NONE):");

            String contact = inputValidator.readContactNumber();

            RescueIncident newIncident = incidentService.createIncident(
                    animalType, condition, location, animalCount,
                    immediateDanger, environmentRisk, requirements, contact
            );
            System.out.println("\nIncident reported successfully!");
            System.out.println(newIncident);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid incident details: " + e.getMessage());
        }
    }

    private void registerTeam() {
        System.out.println("\n--- Register Rescue Team ---");

        try {

            String teamId;
            while (true) {
                teamId = inputValidator.readRequiredText("Team ID: ");
                if (!teamId.matches("(?i)TEAM[0-9]{3}")) {
                    System.out.println("Invalid Team ID. Use format TEAM001.");
                    continue;
                }

                teamId = teamId.toUpperCase();
                boolean exists = false;
                for (RescueTeam team : teamService.getAllTeams()) {
                    if (team.getTeamId().equalsIgnoreCase(teamId)) {
                        exists = true;
                        break;
                    }
                }
                if (!exists) {
                    break;
                }
                System.out.println("Team ID already exists. Please enter a different ID.");
            }

            List<String> members = inputValidator.readTeamMembers();
            List<AnimalType> categories = inputValidator.readAnimalCategories();
            List<String> skills = inputValidator.readSkills();
            List<String> equipment = inputValidator.readRequirements("Team Equipment (comma-separated, or NONE): ");
            String operatingArea = inputValidator.readRequiredText("Operating Area (e.g., Colombo): ");
            TeamStatus availability;
            while (true) {
                availability = inputValidator.readEnum(
                        "Availability (AVAILABLE/UNAVAILABLE): ",
                        TeamStatus.class
                );
                if (availability == TeamStatus.ASSIGNED) {
                    System.out.println("Assigned status is determined automatically.");
                } else {
                    break;
                }
            }
            int maxIncidents = inputValidator.readPositiveInt("Maximum Incidents: ");

            RescueTeam newTeam = teamService.createRescueTeam(teamId, members, categories, skills, equipment,availability, maxIncidents, 0, operatingArea);

            System.out.println("\nRescue team registered successfully!");
            System.out.println(newTeam);

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }

    private void assignTeam() {
        System.out.println("\n--- Find and Assign Rescue Team ---");

        List<RescueIncident> pendingIncidents = new ArrayList<>();
        for (RescueIncident incident : incidentService.getAllIncidents()) {
            if (incident.getStatus() == IncidentStatus.PENDING_ASSIGNMENT) {
                pendingIncidents.add(incident);
            }
        }
        pendingIncidents.sort(
                Comparator.comparingInt(incident ->
                        incident.getPriority().ordinal())
        );
        if (pendingIncidents.isEmpty()) {
            System.out.println("No pending incidents available.");
            return;
        }
        ConcurrentProcessingService processor = new ConcurrentProcessingService(assignmentService, incidentService);

        List<List<RescueTeam>> searchResults = processor.searchTeamsConcurrently(pendingIncidents);
        try {
            System.out.print("Enter Incident ID: ");
            String incidentId = scanner.nextLine().trim().toUpperCase();

            RescueIncident incident = incidentService.findIncidentById(incidentId);

            if (incident == null) {
                System.out.println("Incident not found.");
                return;
            }

            if (incident.getStatus() != IncidentStatus.PENDING_ASSIGNMENT) {
                System.out.println("This incident is not pending assignment.");
                return;
            }

            int index = pendingIncidents.indexOf(incident);
            List<RescueTeam> suitableTeams = searchResults.get(index);

            if (suitableTeams.isEmpty()) {
                System.out.println("No suitable rescue teams available.");
                System.out.println("Incident remains pending assignment.");
                return;
            }

            System.out.println("\nSuitable Rescue Teams:");

            for (RescueTeam team : suitableTeams) {
                System.out.println(team);
            }

            System.out.print("\nEnter Team ID to assign (or 0 to cancel): ");
            String teamId = scanner.nextLine().trim();

            if (teamId.equals("0")) {
                System.out.println("Assignment cancelled.");
                return;
            }

            assignmentService.assignTeam(incidentId, teamId);

            System.out.println("Rescue team assigned successfully!");
            System.out.println(incident);

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Assignment failed: " + e.getMessage());
        }
    }

    private void updateStatus() {
        System.out.println("\n--- Update Incident Status ---");

        try {
            System.out.println("\n===== INCIDENTS AVAILABLE FOR STATUS UPDATE =====");
            boolean found = false;
            for (RescueIncident incident : incidentService.getAllIncidents()) {
                if (incident.getStatus() == IncidentStatus.ASSIGNED ||
                        incident.getStatus() == IncidentStatus.IN_PROGRESS) {

                    System.out.println(
                            incident.getIncidentId() + " | " +
                                    incident.getStatus() + " | " +
                                    incident.getAnimalType() + " | " +
                                    incident.getLocation() + " | " +
                                    incident.getAssignedTeam().getTeamId()
                    );
                    found = true;
                }
            }
            if (!found) {
                System.out.println("No incidents available for status updates.");
                return;
            }
            System.out.print("Enter Incident ID: ");
            String incidentId = scanner.nextLine().trim().toUpperCase();

            RescueIncident incident = incidentService.findIncidentById(incidentId);

            if (incident == null) {
                System.out.println("Incident not found.");
                return;
            }
            if (incident.getStatus() != IncidentStatus.ASSIGNED &&
                    incident.getStatus() != IncidentStatus.IN_PROGRESS) {
                System.out.println("This incident is not eligible for a status update.");
                return;
            }
            System.out.println("Current Status: " + incident.getStatus());

            IncidentStatus newStatus = inputValidator.readEnum("New Status (IN_PROGRESS/COMPLETED): ", IncidentStatus.class);

            assignmentService.updateIncidentStatus(incidentId, newStatus);

            System.out.println("Incident status updated successfully!");
            System.out.println(incident);

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Status update failed: " + e.getMessage());
        }
    }

    private void generateReport() {
        System.out.println("\n--- Generate Rescue Report ---");

        try {
            ReportService reportService = new ReportService();
            String reportPath = "report/rescue_report.txt";

            reportService.generateReport(
                    incidentService.getAllIncidents(), reportPath);

            System.out.println("Report generated successfully!");

        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Report generation failed: " + e.getMessage());
        }
    }

    private boolean saveAndExit() {
        try {
            incidentFileHandler.saveIncidents(
                    incidentService.getAllIncidents(), incidentPath);

            teamFileHandler.saveTeams(
                    teamService.getAllTeams(), teamPath);

            System.out.println("Data saved successfully. Goodbye!");
            return true;

        } catch (IOException e) {
            System.out.println("Save failed: " + e.getMessage());
            return false;
        }
    }

}
