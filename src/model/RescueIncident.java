package model;

import console.InputValidator;
import enums.*;
import java.util.List;

public class RescueIncident {

    // Main incident details
    private String incidentId;
    private AnimalType animalType;
    private IncidentCondition condition;
    private String location;
    private int animalCount;
    private boolean immediateDanger;
    private EnvironmentRisk environmentRisk;
    private List<String> specialRequirements;
    private String reporterContact;

    // Details managed by the system
    private Priority priority;
    private IncidentStatus status;
    private RescueTeam assignedTeam;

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

        // Validate details using shared validation methods
        this.incidentId = InputValidator.validateRequiredText(incidentId);
        this.location = InputValidator.validateDistrict(location);

        setAnimalType(animalType);
        setCondition(condition);
        setAnimalCount(animalCount);
        setImmediateDanger(immediateDanger);
        setSpecialRequirements(specialRequirements);
        setReporterContact(reporterContact);

        this.environmentRisk = InputValidator.validateNotNull(
                environmentRisk, "Environmental risk cannot be null."
        );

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
        return List.copyOf(specialRequirements);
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

    public RescueTeam getAssignedTeam() {
        return assignedTeam;
    }

    // Setters reuse the shared validation methods
    public void setAnimalType(AnimalType animalType) {
        this.animalType = InputValidator.validateNotNull(
                animalType, "Animal type cannot be empty."
        );
    }

    public void setCondition(IncidentCondition condition) {
        this.condition = InputValidator.validateNotNull(
                condition, "Incident condition cannot be empty."
        );
    }

    public void setAnimalCount(int animalCount) {
        this.animalCount = InputValidator.validatePositiveInt(animalCount);
    }

    public void setImmediateDanger(boolean immediateDanger) {
        this.immediateDanger = immediateDanger;
    }

    public void setSpecialRequirements(List<String> specialRequirements) {
        this.specialRequirements = InputValidator.validateRequirements(
                specialRequirements
        );
    }

    public void setReporterContact(String reporterContact) {
        this.reporterContact = InputValidator.validateContactNumber(
                reporterContact
        );
    }

    public void setPriority(Priority priority) {
        this.priority = InputValidator.validateNotNull(
                priority, "Priority cannot be null."
        );
    }

    public void setAssignedTeam(RescueTeam assignedTeam) {
        this.assignedTeam = InputValidator.validateNotNull(
                assignedTeam, "Assigned team cannot be null."
        );
    }

    public void setStatus(IncidentStatus status) {
        this.status = InputValidator.validateNotNull(
                status, "Incident status cannot be null."
        );
    }

    // Display incident details in a readable format
    @Override
    public String toString() {
        return "\n--- " + incidentId + " | " + priority + " | " + status +
                " | Team: " + (assignedTeam == null ? "None" : assignedTeam.getTeamId()) + " ---\n" +
                "Animal: " + animalType + " | Condition: " + condition +
                " | Count: " + animalCount + " | Location: " + location + "\n" +
                "Danger: " + immediateDanger + " | Risk: " + environmentRisk +
                " | Equipment: " + specialRequirements + " | Contact: " + reporterContact + "\n";
    }
}