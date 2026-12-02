package service;

import enums.AnimalType;
import enums.EnvironmentRisk;
import enums.IncidentCondition;
import model.RescueIncident;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;


public class IncidentService {
    private static final Logger logger = Logger.getLogger(IncidentService.class.getName());

    // Stores all incidents managed by this service.
    private List<RescueIncident> incidents = new ArrayList<>();
    private final AssessmentService<enums.Priority> priorityAssessment = new PriorityAssessment();

    // Keeps track of the next number used when generating incident IDs.
    private int nextIncidentNumber = 1;

    // Adds a new incident to the system after checking that it is valid
    // and that its ID has not already been used.
    public synchronized void reportIncident(RescueIncident incident) {
        if (incident == null) {
            throw new IllegalArgumentException("Incident cannot be null.");
        }

        // Prevents two incidents from having the same ID.
        if (findIncidentById(incident.getIncidentId()) != null) {
            logger.warning("Duplicate incident ID: " + incident.getIncidentId());
            throw new IllegalArgumentException(
                    "An incident with this ID already exists."
            );
        }

        incidents.add(incident);
        String id = incident.getIncidentId();
        if (id.matches("INC\\d+")) {
            int number = Integer.parseInt(id.substring(3));
            if (number >= nextIncidentNumber) {
                nextIncidentNumber = number + 1;
            }
        }
        logger.info("Incident registered: " + incident.getIncidentId() + " | Priority: " + incident.getPriority());
    }

    // Searches for an incident using its ID.
    public synchronized RescueIncident findIncidentById(String incidentId) {

        if (incidentId == null || incidentId.isBlank()) {
            throw new IllegalArgumentException("Incident ID cannot be empty.");
        }

        for (RescueIncident incident : incidents) {
            if (incident.getIncidentId().equals(incidentId)) {
                return incident; // Returns the matching incident.
            }
        }

        // Returns null if no incident with that ID exists.
        return null;
    }

    // Generates a unique-looking incident ID using an increasing number.
    private synchronized String generateIncidentId() {
        String incidentId = String.format("INC%03d", nextIncidentNumber);
        nextIncidentNumber++;
        return incidentId;
    }

    // Creates a new incident, assigns it an ID, and registers it in the system.
    public RescueIncident createIncident(
            AnimalType animalType,
            IncidentCondition condition,
            String location,
            int animalCount,
            boolean immediateDanger,
            EnvironmentRisk environmentRisk,
            List<String> specialRequirements,
            String reporterContact) {

        // Generates an ID for the new incident.
        String incidentId = generateIncidentId();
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
        incident.setPriority(priorityAssessment.assess(incident));
        reportIncident(incident);
        return incident;
    }

    // Returns the total number of incidents currently stored.
    public  synchronized int getIncidentCount() {
        return incidents.size();
    }

    // Returns a copy of the list containing all incidents.
    public synchronized List<RescueIncident> getAllIncidents() {
        return new ArrayList<>(incidents);
    }

    public synchronized void loadIncidents(List<RescueIncident> loadedIncidents) {

        for (RescueIncident incident : loadedIncidents) {

            if (findIncidentById(incident.getIncidentId()) != null) {
                throw new IllegalArgumentException(
                        "Duplicate incident ID: " + incident.getIncidentId()
                );
            }

            incidents.add(incident);

            String id = incident.getIncidentId();

            if (id.matches("INC\\d+")) {

                int number = Integer.parseInt(id.substring(3));

                if (number >= nextIncidentNumber) {
                    nextIncidentNumber = number + 1;
                }
            }
        }
    }
}