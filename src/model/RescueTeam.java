package model;

import enums.AnimalType;
import enums.TeamStatus;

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
        this.teamId = teamId;
        this.teamMembers = teamMembers;
        this.animalCategories = animalCategories;
        this.rescueSkills = rescueSkills;
        this.equipment = equipment;
        this.availability = availability;
        this.maxIncidents = maxIncidents;
        this.currentWorkload = currentWorkload;
    }

    // Getters
    public String getTeamId() {
        return teamId;
    }

    public List<String> getTeamMembers() {
        return teamMembers;
    }

    public List<AnimalType> getAnimalCategories() {
        return animalCategories;
    }

    public List<String> getRescueSkills() {
        return rescueSkills;
    }

    public List<String> getEquipment() {
        return equipment;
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
        this.teamMembers = teamMembers;
    }

    public void setAnimalCategories(List<AnimalType> animalCategories) {
        this.animalCategories = animalCategories;
    }

    public void setRescueSkills(List<String> rescueSkills) {
        this.rescueSkills = rescueSkills;
    }

    public void setEquipment(List<String> equipment) {
        this.equipment = equipment;
    }

    public void setAvailability(TeamStatus availability) {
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
        return "RescueTeam{" +
                "teamId='" + teamId + '\'' +
                ", teamMembers=" + teamMembers +
                ", rescueSkills=" + rescueSkills +
                ", equipment=" + equipment +
                ", animalCategories=" + animalCategories +
                ", availability=" + availability +
                ", currentWorkload=" + currentWorkload +
                ", maxIncidents=" + maxIncidents +
                '}';
    }

    // Check if the team is available
    public boolean isAvailable() {
        if (availability == TeamStatus.AVAILABLE && currentWorkload < maxIncidents) {
            return true;
        }
        return false;
    }

}
