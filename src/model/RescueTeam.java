package model;

import enums.AnimalType;
import enums.TeamStatus;

import java.util.ArrayList;
import java.util.List;


public class RescueTeam {
    //Declare the main variables
    private String teamId;
    private List<String> teamMembers;
    private List<AnimalType> animalCategories;
    private List<String> rescueSkills;
    private List<String> equipment;
    private TeamStatus availability;
    private int maxIncidents;
    private int currentWorkload;

    //create Rescue team using constructor
    public RescueTeam(
            String teamId,
            List<String> teamMembers,
            List<AnimalType> animalCategories,
            List<String> rescueSkills,
            List<String> equipment,
            TeamStatus availability,
            int maxIncidents,
            int currentWorkload
    ){
        // team must have a team ID and cannot have maxIncident capacity less than 0
        if (teamId == null || teamId.isBlank()) {
            throw new IllegalArgumentException("Team ID cannot be empty.");
        }
        if (maxIncidents <= 0) {
            throw new IllegalArgumentException("Maximum incidents must be greater than zero.");
        }
        if (currentWorkload < 0 || currentWorkload > maxIncidents) {
            throw new IllegalArgumentException(
                    "Current workload must be between zero and maximum capacity."
            );
        }
        if (teamMembers == null || teamMembers.isEmpty()) {
            throw new IllegalArgumentException("Team must have at least one member.");
        }

        if (animalCategories == null || animalCategories.isEmpty()) {
            throw new IllegalArgumentException("Team must support at least one animal category.");
        }

        if (rescueSkills == null || rescueSkills.isEmpty()) {
            throw new IllegalArgumentException("Team must have at least one rescue skill.");
        }

        if (equipment == null) {
            throw new IllegalArgumentException("Equipment list cannot be null.");
        }

        if (availability == null) {
            throw new IllegalArgumentException("Team availability cannot be null.");
        }

        this.teamId = teamId;
        this.teamMembers = new ArrayList<>(teamMembers);
        this.animalCategories = new ArrayList<>(animalCategories);
        this.rescueSkills = new ArrayList<>(rescueSkills);
        this.equipment = new ArrayList<>(equipment);
        this.availability = availability;
        this.maxIncidents = maxIncidents;
        this.currentWorkload = currentWorkload;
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

    public TeamStatus getAvailability() {
        return availability;
    }

    public int getMaxIncidents() {
        return maxIncidents;
    }

    public int getCurrentWorkload() {
        return currentWorkload;
    }

    // Setters
    public void setTeamMembers(List<String> teamMembers) {
        if (teamMembers == null || teamMembers.isEmpty()) {
            throw new IllegalArgumentException(
                    "Team must have at least one member."
            );
        }
        this.teamMembers = new ArrayList<>(teamMembers);
    }

    public void setAnimalCategories(List<AnimalType> animalCategories) {
        if (animalCategories == null || animalCategories.isEmpty()) {
            throw new IllegalArgumentException(
                    "Team must support at least one animal category."
            );
        }
        this.animalCategories = new ArrayList<>(animalCategories);
    }

    public void setRescueSkills(List<String> rescueSkills) {
        if (rescueSkills == null || rescueSkills.isEmpty()) {
            throw new IllegalArgumentException(
                    "Team must have at least one rescue skill."
            );
        }
        this.rescueSkills = new ArrayList<>(rescueSkills);
    }

    public void setEquipment(List<String> equipment) {
        if (equipment == null) {
            throw new IllegalArgumentException(
                    "Equipment list cannot be null."
            );
        }
        this.equipment = new ArrayList<>(equipment);
    }

    public void setAvailability(TeamStatus availability) {
        if (availability == null) {
            throw new IllegalArgumentException("Team availability cannot be null.");
        }
        this.availability = availability;
    }
    public void setTeamId(String teamId) {
        if (teamId == null || teamId.isBlank()) {
            throw new IllegalArgumentException("Team ID cannot be empty.");
        }
        this.teamId = teamId;
    }

    public void setMaxIncidents(int maxIncidents) {
        if (maxIncidents <= 0) {
            throw new IllegalArgumentException(
                    "Maximum incidents must be greater than zero."
            );
        }
        if (maxIncidents < currentWorkload) {
            throw new IllegalArgumentException(
                    "Maximum incidents cannot be less than current workload."
            );
        }
        this.maxIncidents = maxIncidents;
    }

    public void setCurrentWorkload(int currentWorkload) {
        if (currentWorkload < 0 || currentWorkload > maxIncidents) {
            throw new IllegalArgumentException(
                    "Current workload must be between zero and maximum capacity."
            );
        }
        this.currentWorkload = currentWorkload;
    }

    @Override
    public String toString() {
        return "Team ID: " + teamId +
                " | Members: " + teamMembers +
                " | Animals: " + animalCategories +
                " | Skills: " + rescueSkills +
                " | Equipment: " + equipment +
                " | Status: " + availability +
                " | Workload: " + currentWorkload + "/" + maxIncidents;
    }

    // Check if the team is available
    public boolean isAvailable() {
        if (availability == TeamStatus.AVAILABLE && currentWorkload < maxIncidents) {
            return true;
        }
        return false;
    }

}
