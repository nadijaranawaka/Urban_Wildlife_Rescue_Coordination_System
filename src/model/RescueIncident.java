package model;

import enums.*;
import java.util.List;

public class RescueIncident {

    // Stores the main details of a reported wildlife incident
    private String incidentId;
    private AnimalType animalType;
    private IncidentCondition condition;
    private String location;
    private int animalCount;
    private boolean immediateDanger;
    private EnvironmentRisk environmentRisk;
    private List<String> specialRequirements;
    private String reporterContact;

    // These are set when the incident is created and updated by the system later
    private Priority priority;
    private IncidentStatus status;
    private RescueTeam assignedTeam;

    // Creates an incident using the details provided by the reporter
    public RescueIncident(
            String incidentId,
            AnimalType animalType,
            IncidentCondition condition,
            String location,
            int animalCount,
            boolean immediateDanger,
            EnvironmentRisk environmentRisk,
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
        if (environmentRisk == null) {
            throw new IllegalArgumentException(
                    "Environmental risk cannot be null."
            );
        }

        // Store the details passed into the constructor
        this.incidentId = incidentId;
        this.animalType = animalType;
        this.condition = condition;
        this.location = location;
        this.animalCount = animalCount;
        this.immediateDanger = immediateDanger;
        this.environmentRisk = environmentRisk;
        this.specialRequirements = specialRequirements;
        this.reporterContact = reporterContact;
        this.priority = Priority.MEDIUM;
        this.status = IncidentStatus.PENDING_ASSIGNMENT;
        this.assignedTeam = null;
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
    public EnvironmentRisk getEnvironmentRisk() {
        return environmentRisk;
    }

    // Returns the team assigned to this incident
    public RescueTeam getAssignedTeam() {
        return assignedTeam;
    }

    // Returns the incident details in a readable format
    @Override
    public String toString() {
        return "\n========== RESCUE INCIDENT ==========\n" +
                "Incident ID        : " + incidentId + "\n" +
                "Animal Type        : " + animalType + "\n" +
                "Condition           : " + condition + "\n" +
                "Location            : " + location + "\n" +
                "Animal Count        : " + animalCount + "\n" +
                "Immediate Danger    : " + immediateDanger + "\n" +
                "Environmental Risk  : " + environmentRisk + "\n" +
                "Special Requirements: " + specialRequirements + "\n" +
                "Reporter Contact    : " + reporterContact + "\n" +
                "Priority            : " + priority + "\n" +
                "Status              : " + status + "\n" +
                "Assigned Team       : " + (assignedTeam == null ? "None" : assignedTeam.getTeamId()) + "\n" +
                "=====================================";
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
    public void setPriority(Priority priority) {
        this.priority = priority;
    }
    public void setAssignedTeam(RescueTeam assignedTeam) {
        if (assignedTeam == null) {
            throw new IllegalArgumentException("Assigned team cannot be null.");
        }

        this.assignedTeam = assignedTeam;
    }
    public void setStatus(IncidentStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Incident status cannot be null.");
        }

        this.status = status;
    }
}