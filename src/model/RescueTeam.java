package model;

import console.InputValidator;
import enums.AnimalType;
import enums.TeamStatus;

import java.util.ArrayList;
import java.util.List;

public class RescueTeam {

    // Main rescue team details
    private String teamId;
    private List<String> teamMembers;
    private List<AnimalType> animalCategories;
    private List<String> rescueSkills;
    private List<String> equipment;
    private TeamStatus availability;
    private int maxIncidents;
    private int currentWorkload;
    private String operatingArea;

    public RescueTeam(
            String teamId,
            List<String> teamMembers,
            List<AnimalType> animalCategories,
            List<String> rescueSkills,
            List<String> equipment,
            TeamStatus availability,
            int maxIncidents,
            int currentWorkload,
            String operatingArea) {

        // Reuse validation through setters
        this.teamId = InputValidator.validateTeamId(teamId);

        setTeamMembers(teamMembers);
        setAnimalCategories(animalCategories);
        setRescueSkills(rescueSkills);
        setEquipment(equipment);
        setAvailability(availability);
        setMaxIncidents(maxIncidents);
        setCurrentWorkload(currentWorkload);
        setOperatingArea(operatingArea);
    }

    // Getters
    public String getTeamId() {
        return teamId;
    }

    public List<String> getTeamMembers() {
        return new ArrayList<>(teamMembers);
    }

    public List<AnimalType> getAnimalCategories() {
        return new ArrayList<>(animalCategories);
    }

    public List<String> getRescueSkills() {
        return new ArrayList<>(rescueSkills);
    }

    public List<String> getEquipment() {
        return new ArrayList<>(equipment);
    }

    // Determine availability based on current workload
    public TeamStatus getAvailability() {
        if (availability == TeamStatus.UNAVAILABLE
                || currentWorkload >= maxIncidents) {
            return TeamStatus.UNAVAILABLE;
        }

        if (currentWorkload > 0) {
            return TeamStatus.ASSIGNED;
        }

        return TeamStatus.AVAILABLE;
    }

    public TeamStatus getStoredAvailability() {
        return availability;
    }

    public int getMaxIncidents() {
        return maxIncidents;
    }

    public int getCurrentWorkload() {
        return currentWorkload;
    }

    public String getOperatingArea() {
        return operatingArea;
    }

    // Setters use shared validation methods
    public void setTeamMembers(List<String> teamMembers) {
        this.teamMembers = InputValidator.validateTeamMembers(teamMembers);
    }

    public void setAnimalCategories(List<AnimalType> animalCategories) {
        this.animalCategories =
                InputValidator.validateAnimalCategories(animalCategories);
    }

    public void setRescueSkills(List<String> rescueSkills) {
        this.rescueSkills = InputValidator.validateSkills(rescueSkills);
    }

    public void setEquipment(List<String> equipment) {
        this.equipment = InputValidator.validateRequirements(equipment);
    }

    public void setAvailability(TeamStatus availability) {
        InputValidator.validateNotNull(
                availability, "Team availability cannot be null."
        );

        if (availability == TeamStatus.ASSIGNED) {
            throw new IllegalArgumentException(
                    "Assigned status is determined automatically."
            );
        }

        this.availability = availability;
    }

    // Capacity and workload depend on the team's current state
    public void setMaxIncidents(int maxIncidents) {
        InputValidator.validatePositiveInt(maxIncidents);

        if (maxIncidents < currentWorkload) {
            throw new IllegalArgumentException(
                    "Maximum incidents cannot be less than current workload."
            );
        }

        this.maxIncidents = maxIncidents;
    }

    public void setCurrentWorkload(int currentWorkload) {
        if (currentWorkload < 0 || currentWorkload > maxIncidents) {
            throw new IllegalArgumentException("Invalid team workload.");
        }

        this.currentWorkload = currentWorkload;
    }

    public void setOperatingArea(String operatingArea) {
        this.operatingArea = InputValidator.validateDistrict(operatingArea);
    }

    // Check whether the team can accept another incident
    public boolean isAvailable() {
        return getAvailability() != TeamStatus.UNAVAILABLE;
    }

    @Override
    public String toString() {
        return "Team ID: " + teamId +
                " | Members: " + teamMembers +
                " | Animals: " + animalCategories +
                " | Skills: " + rescueSkills +
                " | Equipment: " + equipment +
                " | Operating Area: " + operatingArea +
                " | Status: " + getAvailability() +
                " | Workload: " + currentWorkload + "/" + maxIncidents;
    }
}