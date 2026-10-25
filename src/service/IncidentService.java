package service;

import enums.AnimalType;
import enums.IncidentCondition;
import model.RescueIncident;
import java.util.ArrayList;
import java.util.List;

public class IncidentService {

    // Stores all incidents managed by this service.
    private List<RescueIncident> incidents = new ArrayList<>();

    // Keeps track of the next number used when generating incident IDs.
    private int nextIncidentNumber = 1;

    // Adds a new incident to the system after checking that it is valid
    // and that its ID has not already been used.
    public void reportIncident(RescueIncident incident) {
        if (incident == null) {
            throw new IllegalArgumentException("Incident cannot be null.");
        }

        // Prevents two incidents from having the same ID.
        if (findIncidentById(incident.getIncidentId()) != null) {
            throw new IllegalArgumentException(
                    "An incident with this ID already exists."
            );
        }

        incidents.add(incident);
    }

    // Searches for an incident using its ID.
    public RescueIncident findIncidentById(String incidentId) {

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

    // Returns a copy of the list containing all incidents.
    public List<RescueIncident> getAllIncidents() {
        return new ArrayList<>(incidents);
    }

    // Generates a unique-looking incident ID using an increasing number.
    private String generateIncidentId() {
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
                specialRequirements,
                reporterContact
        );
        reportIncident(incident);
        return incident;
    }

    // Returns the total number of incidents currently stored.
    public int getIncidentCount() {
        return incidents.size();
    }
}