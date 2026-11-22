import console.ConsoleMenu;
import enums.IncidentStatus;
import model.RescueIncident;
import model.RescueTeam;
import service.ConcurrentProcessingService;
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
            File teamFile = new File(teamPath);
            if (teamFile.exists()) {
                List<RescueTeam> loadedTeams = teamFileHandler.loadTeams(teamPath);
                teamService.loadTeams(loadedTeams);
            }

            File incidentFile = new File(incidentPath);
            if (incidentFile.exists()) {
                List<RescueIncident> loadedIncidents = incidentFileHandler.loadIncidents(incidentPath, teamService.getAllTeams());
                ConcurrentProcessingService processor = new ConcurrentProcessingService(assignmentService, incidentService);
                List<RescueIncident> processedIncidents = processor.processIncidents(loadedIncidents);
                processor.registerIncidentsConcurrently(processedIncidents);
                for (RescueTeam team : teamService.getAllTeams()) {
                    int workload = 0;

                    for (RescueIncident incident : incidentService.getAllIncidents()) {
                        if (incident.getAssignedTeam() != null
                                && incident.getAssignedTeam().getTeamId().equals(team.getTeamId())
                                && (incident.getStatus() == IncidentStatus.ASSIGNED
                                || incident.getStatus() == IncidentStatus.IN_PROGRESS)) {
                            workload++;
                        }
                    }

                    if (workload > team.getMaxIncidents()) {
                        throw new IllegalStateException(
                                "Team " + team.getTeamId() + " exceeds maximum capacity."
                        );
                    }

                    team.setCurrentWorkload(workload);
                }

            }
            System.out.println("Welcome to the Wildlife Rescue Coordination System!");
            ConsoleMenu menu = new ConsoleMenu(incidentService,teamService,assignmentService,incidentFileHandler,teamFileHandler);
            menu.start();

        } catch (IOException | IllegalArgumentException | IllegalStateException e) {
            System.out.println("Startup Error: " + e.getMessage());
            System.out.println("Application stopped to protect saved data.");
            return;

        }

    }
}