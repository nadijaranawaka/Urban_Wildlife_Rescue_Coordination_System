package model;

import enums.IncidentCondition;
import enums.IncidentStatus;
import enums.AnimalType;
import enums.Priority;

import java.util.List;

public class RescueIncident {

    // Stores the main details of a reported wildlife incident
    private String incidentId;
    private AnimalType animalType;
    private IncidentCondition condition;
    private String location;
    private int animalCount;
    private boolean immediateDanger;
    private List<String> specialRequirements;
    private String reporterContact;

    // These are set when the incident is created and updated by the system later
    private Priority priority;
    private IncidentStatus status;

    // Creates an incident using the details provided by the reporter
    public RescueIncident(
            String incidentId,
            AnimalType animalType,
            IncidentCondition condition,
            String location,
            int animalCount,
            boolean immediateDanger,
            List<String> specialRequirements,
            String reporterContact) {

        // Check that the required details are valid before creating the incident
        if (incidentId == null || incidentId.isBlank()) {
            throw new IllegalArgumentException("Incident ID cannot be empty.");
        }

        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Location cannot be empty.");
        }

        if (animalCount <= 0) {
            throw new IllegalArgumentException("Animal count must be greater than zero.");
        }
        if (animalType == null) {
            throw new IllegalArgumentException("Animal type cannot be empty.");
        }

        if (condition == null) {
            throw new IllegalArgumentException("Incident condition cannot be empty.");
        }

        // Store the details passed into the constructor
        this.incidentId = incidentId;
        this.animalType = animalType;
        this.condition = condition;
        this.location = location;
        this.animalCount = animalCount;
        this.immediateDanger = immediateDanger;
        this.specialRequirements = specialRequirements;
        this.reporterContact = reporterContact;

        // Every new incident starts with a default priority and awaits team assignment
        this.priority = Priority.MEDIUM;
        this.status = IncidentStatus.PENDING_ASSIGNMENT;
    }

    // Getters
    public String getIncidentId() {
        return incidentId;
    }

    public AnimalType getAnimalType() {
        return animalType;
    }

    public IncidentCondition getCondition() {
        return condition;
    }

    public String getLocation() {
        return location;
    }

    public int getAnimalCount() {
        return animalCount;
    }

    public boolean isImmediateDanger() {
        return immediateDanger;
    }

    public List<String> getSpecialRequirements() {
        return specialRequirements;
    }

    public String getReporterContact() {
        return reporterContact;
    }

    public Priority getPriority() {
        return priority;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    // Returns the incident details in a readable format
    @Override
    public String toString() {
        return "RescueIncident{" +
                "incidentId='" + incidentId + '\'' +
                ", animalType=" + animalType +
                ", condition=" + condition +
                ", location='" + location + '\'' +
                ", animalCount=" + animalCount +
                ", immediateDanger=" + immediateDanger +
                ", specialRequirements=" + specialRequirements +
                ", reporterContact='" + reporterContact + '\'' +
                ", priority=" + priority +
                ", status=" + status +
                '}';
    }

    // Setters allow selected incident details to be corrected when needed
    public void setAnimalType(AnimalType animalType) {
        if (animalType == null) {
            throw new IllegalArgumentException("Animal type cannot be empty.");
        }
        this.animalType = animalType;
    }

    public void setCondition(IncidentCondition condition) {
        if (condition == null) {
            throw new IllegalArgumentException("Incident condition cannot be empty.");
        }
        this.condition = condition;
    }

    public void setAnimalCount(int animalCount) {
        if (animalCount <= 0) {
            throw new IllegalArgumentException("Animal count must be greater than zero.");
        }
        this.animalCount = animalCount;
    }
    public void setImmediateDanger(boolean immediateDanger) {
        this.immediateDanger = immediateDanger;
    }

    public void setSpecialRequirements(List<String> specialRequirements) {
        if (specialRequirements == null) {
            throw new IllegalArgumentException("Special requirements cannot be null.");
        }
        this.specialRequirements = specialRequirements;
    }

    public void setReporterContact(String reporterContact) {
        if (reporterContact == null || reporterContact.isBlank()) {
            throw new IllegalArgumentException("Reporter contact cannot be empty.");
        }
        this.reporterContact = reporterContact;
    }
}