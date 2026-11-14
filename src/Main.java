import enums.*;
import model.RescueIncident;
import service.AssignmentService;
import service.IncidentService;

import java.util.List;
import model.RescueTeam;
import service.RescueTeamService;
import storage.IncidentFileHandler;
import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        IncidentService incidentService = new IncidentService();
        AnimalType animalType = AnimalType.BIRD;
        IncidentCondition condition = IncidentCondition.DISPLACED;
        EnvironmentRisk environmentRisk = EnvironmentRisk.LOW;

        RescueIncident incident = incidentService.createIncident(
                animalType,
                condition,
                "Colombo",
                1,
                false,
                environmentRisk,
                List.of("First Aid Kit"),
                "0775196167"
        );
        incidentService.getAllIncidents().forEach(System.out::println);

        RescueTeamService teamService = new RescueTeamService();

        RescueTeam team = teamService.createRescueTeam(
                "TEAM001",
                List.of("John", "David"),
                List.of(AnimalType.BIRD, AnimalType.MAMMAL),
                List.of("First Aid", "Animal Handling"),
                List.of("First Aid Kit", "Rescue Cage"),
                TeamStatus.AVAILABLE,
                5,
                0
        );

        teamService.getAllTeams().forEach(System.out::println);

        AssignmentService assignmentService =
                new AssignmentService(incidentService, teamService);

        System.out.println("Animal Compatible: "
                + assignmentService.isAnimalCompatible(incident, team));

        System.out.println("Equipment Compatible: "
                + assignmentService.hasRequiredEquipment(incident, team));

        System.out.println("Skills Compatible: "
                + assignmentService.hasRequiredSkills(incident, team));

        System.out.println("Team Available: "
                + assignmentService.isTeamAvailable(team));

        System.out.println("Incident Requirements: "
                + incident.getSpecialRequirements());

        System.out.println("Team Equipment: "
                + team.getEquipment());

        assignmentService.assignTeam(
                incident.getIncidentId(),
                team.getTeamId()
        );

        System.out.println("Incident Status: " + incident.getStatus());

        System.out.println("Assigned Team: "
                + incident.getAssignedTeam().getTeamId());

        System.out.println("Team Workload: "
                + team.getCurrentWorkload());

        try {
            assignmentService.assignTeam(
                    incident.getIncidentId(),
                    team.getTeamId()
            );
        } catch (IllegalStateException e) {
            System.out.println("Assignment Error: " + e.getMessage());
        }
        System.out.println("\n--- Incident Status Update Test ---");

        // Start the rescue operation
        assignmentService.updateIncidentStatus(
                incident.getIncidentId(),
                IncidentStatus.IN_PROGRESS
        );

        System.out.println("Status: " + incident.getStatus());
        System.out.println("Workload: " + team.getCurrentWorkload());

        // Complete the rescue operation
        assignmentService.updateIncidentStatus(
                incident.getIncidentId(),
                IncidentStatus.COMPLETED
        );

        System.out.println("Status: " + incident.getStatus());
        System.out.println("Workload: " + team.getCurrentWorkload());
        System.out.println("\n--- Invalid Status Test ---");

        try {
            assignmentService.updateIncidentStatus(
                    incident.getIncidentId(),
                    IncidentStatus.IN_PROGRESS
            );

        } catch (IllegalStateException e) {
            System.out.println("Status Error: " + e.getMessage());
        }

        System.out.println("\n--- Workload Validation Test ---");

        try {
            team.setCurrentWorkload(-1);
        } catch (IllegalArgumentException e) {
            System.out.println("Workload Error: " + e.getMessage());
        }
        IncidentFileHandler fileHandler = new IncidentFileHandler();
        try {
            fileHandler.saveIncidents(
                    incidentService.getAllIncidents(),
                    "data/incidents.csv"
            );
            List<RescueIncident> loadedIncidents =
                    fileHandler.loadIncidents("data/incidents.csv");

            System.out.println("Total Loaded: " + loadedIncidents.size());

            for (RescueIncident loaded : loadedIncidents) {

                System.out.println("ID: " + loaded.getIncidentId());
                System.out.println("Animal: " + loaded.getAnimalType());
                System.out.println("Priority: " + loaded.getPriority());
                System.out.println("Status: " + loaded.getStatus());
                System.out.println("Requirements: " + loaded.getSpecialRequirements());
            }

        } catch (IOException e) {
            System.out.println("Loading Error: " + e.getMessage());
        }
    }

}