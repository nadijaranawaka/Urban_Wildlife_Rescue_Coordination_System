import model.RescueIncident;
import model.RescueTeam;
import service.IncidentService;
import service.RescueTeamService;
import service.AssignmentService;
import storage.IncidentFileHandler;
import storage.RescueTeamFileHandler;

import java.io.File;
import java.io.IOException;
import java.util.List;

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

        } catch (IOException | IllegalArgumentException | IllegalStateException e) {

            System.out.println("Startup Error: " + e.getMessage());
            System.out.println("Application stopped to protect saved data.");
            return;

        }

    }
}