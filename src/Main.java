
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
import service.LoggingService;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;


public class Main {
    private static final Logger logger = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {

        // Initialize services
        IncidentService incidentService = new IncidentService();
        RescueTeamService teamService = new RescueTeamService();
        try {
            LoggingService.initializeLogging();
        } catch (IOException e) {
            System.out.println("Warning: Logging could not be initialized.");
        }

        AssignmentService assignmentService = new AssignmentService(incidentService, teamService);

        // Initialize file handlers
        IncidentFileHandler incidentFileHandler = new IncidentFileHandler();
        RescueTeamFileHandler teamFileHandler = new RescueTeamFileHandler();

        // CSV file paths
        String incidentPath = "data/incidents.csv";
        String teamPath = "data/teams.csv";

        System.out.println("=== Wildlife Rescue Coordination System ===");
        logger.info("Application started.");

        try {
            File teamFile = new File(teamPath);
            File incidentFile = new File(incidentPath);

            if (!teamFile.exists()) {
                throw new IOException("Rescue team CSV file not found: " + teamPath);
            }

            if (!incidentFile.exists()) {
                throw new IOException("Incident CSV file not found: " + incidentPath);
            }

            // Load rescue teams
            List<RescueTeam> loadedTeams = teamFileHandler.loadTeams(teamPath);
            teamService.loadTeams(loadedTeams);

            // Load incidents
            List<RescueIncident> loadedIncidents = incidentFileHandler.loadIncidents(incidentPath, teamService.getAllTeams());

            // Process and register incidents concurrently
            ConcurrentProcessingService processor = new ConcurrentProcessingService(assignmentService, incidentService);
            List<RescueIncident> processedIncidents = processor.processIncidents(loadedIncidents);
            processor.registerIncidentsConcurrently(processedIncidents);

            // Recalculate team workloads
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

            System.out.println("Welcome to the Wildlife Rescue Coordination System!");

            ConsoleMenu menu = new ConsoleMenu( incidentService, teamService, assignmentService, incidentFileHandler, teamFileHandler);
            menu.start();
            logger.info("Application closed successfully.");

        } catch (IOException | RuntimeException e) {
            logger.severe("Application stopped due to a startup error.");
            System.out.println("Startup Error: " + e.getMessage());
            System.out.println("Application stopped to protect saved data.");
        }
    }
}
