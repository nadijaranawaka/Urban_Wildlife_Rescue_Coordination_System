
package service;

import enums.Priority;
import model.RescueIncident;
import model.RescueTeam;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.logging.Logger;

public class ConcurrentProcessingService {

    private final AssignmentService assignmentService;
    private final IncidentService incidentService;
    private record SearchResult(String threadName, List<RescueTeam> teams) {}
    private static final Logger logger = Logger.getLogger(ConcurrentProcessingService.class.getName());


    public ConcurrentProcessingService(AssignmentService assignmentService, IncidentService incidentService) {

        this.assignmentService = assignmentService;
        this.incidentService = incidentService;
    }
    public List<RescueIncident> processIncidents( List<RescueIncident> incidents) {
        logger.info("Concurrent priority assessment started.");
        ExecutorService executor = Executors.newFixedThreadPool(3);
        List<Future<RescueIncident>> tasks = new ArrayList<>();
        List<RescueIncident> results = new ArrayList<>();
        try {
            for (RescueIncident incident : incidents) {
                tasks.add(executor.submit(() -> {
                    AssessmentService<Priority> assessment = new PriorityAssessment();
                    Priority priority = assessment.assess(incident);
                    incident.setPriority(priority);
                    return incident;
                }));
            }
            for (Future<RescueIncident> task : tasks) {
                results.add(task.get());
            }
            logger.info("Concurrent priority assessment completed.");
            return results;


        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Incident processing interrupted.", e);

        } catch (ExecutionException e) {
            throw new RuntimeException("Incident processing failed.", e.getCause());

        } finally {
            executor.shutdown();
        }
    }
    public void registerIncidentsConcurrently(List<RescueIncident> incidents) {
        logger.info("Concurrent incident registration started.");
        for (int i = 0; i < incidents.size(); i++) {
            String id = incidents.get(i).getIncidentId();
            if (incidentService.findIncidentById(id) != null) {
                throw new IllegalArgumentException(
                        "Incident already registered: " + id
                );
            }
            for (int j = i + 1; j < incidents.size(); j++) {
                if (id.equals(incidents.get(j).getIncidentId())) {
                    throw new IllegalArgumentException(
                            "Duplicate incident ID: " + id
                    );
                }
            }
        }
        ExecutorService executor = Executors.newFixedThreadPool(3);
        List<Future<?>> tasks = new ArrayList<>();
        try {
            for (RescueIncident incident : incidents) {
                tasks.add(executor.submit(() -> {
                    incidentService.reportIncident(incident);
                    System.out.println(
                            "Thread: " + Thread.currentThread().getName()
                                    + " | Incident: " + incident.getIncidentId()
                                    + " | Priority: " + incident.getPriority()
                                    + " | Registered Successfully"
                    );
                }));
            }

            for (Future<?> task : tasks) {
                task.get();
            }
            logger.info("Concurrent incident registration completed.");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Registration interrupted.", e);

        } catch (ExecutionException e) {
            throw new IllegalStateException(
                    "Registration failed: " + e.getCause().getMessage(),
                    e.getCause()
            );
        } finally {
            executor.shutdown();
        }
    }
    public List<List<RescueTeam>> searchTeamsConcurrently(List<RescueIncident> incidents) {
        logger.info("Concurrent team matching started.");
        ExecutorService executor = Executors.newFixedThreadPool(3);
        List<Future<SearchResult>> tasks = new ArrayList<>();
        List<List<RescueTeam>> results = new ArrayList<>();

        try {
            for (RescueIncident incident : incidents) {
                tasks.add(executor.submit(() -> {
                    List<RescueTeam> teams =
                            assignmentService.findSuitableTeams(incident);

                    return new SearchResult(
                            Thread.currentThread().getName(), teams);
                }));
            }

            System.out.println("\n===== PENDING INCIDENTS (BY PRIORITY) =====");

            for (int i = 0; i < tasks.size(); i++) {
                SearchResult result = tasks.get(i).get();
                results.add(result.teams());

                RescueIncident incident = incidents.get(i);

                System.out.println(
                        incident.getIncidentId() + " | " +
                                incident.getPriority() + " | " +
                                incident.getAnimalType() + " | " +
                                incident.getLocation() + " | " +
                                "Suitable Teams: " + result.teams().size() + " | " +
                                "Thread: " + result.threadName()
                );
            }
            logger.info("Concurrent team matching completed.");
            return results;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Processing interrupted.", e);

        } catch (ExecutionException e) {
            throw new RuntimeException("Team search failed.", e.getCause());

        } finally {
            executor.shutdown();
        }
    }
}
