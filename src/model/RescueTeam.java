package model;

import enums.AnimalType;
import enums.TeamStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;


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
    private String operatingArea;
    private static final List<String> VALID_EQUIPMENT = List.of(
            "Animal Carrier",
            "Climbing Equipment",
            "Water Rescue Equipment",
            "Protective Gloves",
            "Rescue Net",
            "First Aid Kit"
    );
    private static final Set<String> VALID_SKILLS = Set.of(
            "Animal First Aid",
            "Animal Extraction",
            "Animal Handling",
            "Animal Care",
            "Climbing",
            "Swimming"
    );



    //create Rescue team using constructor
    public RescueTeam(
            String teamId,
            List<String> teamMembers,
            List<AnimalType> animalCategories,
            List<String> rescueSkills,
            List<String> equipment,
            TeamStatus availability,
            int maxIncidents,
            int currentWorkload,
            String operatingArea

    ){
        // team must have a team ID and cannot have maxIncident capacity less than 0
        if (teamId == null || teamId.isBlank()) {
            throw new IllegalArgumentException("Team ID cannot be empty.");
        }
        this.teamId = teamId.trim().toUpperCase();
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
        this.teamMembers = new ArrayList<>(teamMembers);
        this.animalCategories = new ArrayList<>(animalCategories);
        this.rescueSkills = validateSkills(rescueSkills);
        this.equipment = validateEquipment(equipment);
        setAvailability(availability);
        this.maxIncidents = maxIncidents;
        this.currentWorkload = currentWorkload;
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
        this.rescueSkills = validateSkills(rescueSkills);
    }
    public void setEquipment(List<String> equipment) {
        this.equipment = validateEquipment(equipment);
    }
    public void setAvailability(TeamStatus availability) {
        if (availability == null) {
            throw new IllegalArgumentException(
                    "Team availability cannot be null."
            );
        }
        if (availability == TeamStatus.ASSIGNED) {
            throw new IllegalArgumentException(
                    "Assigned status is determined automatically."
            );
        }

        this.availability = availability;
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
            throw new IllegalArgumentException("Invalid team workload.");
        }
        this.currentWorkload = currentWorkload;
    }
    public void setOperatingArea(String operatingArea) {
        if (operatingArea == null || operatingArea.isBlank()) {
            throw new IllegalArgumentException("Team operating area cannot be empty.");
        }
        this.operatingArea = operatingArea.trim();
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

    // Check if the team is available
    public boolean isAvailable() {
        return getAvailability() != TeamStatus.UNAVAILABLE;
    }


    // Validate the skills list
    private List<String> validateSkills(List<String> skills) {
        if (skills == null || skills.isEmpty()) {
            throw new IllegalArgumentException("Team must have at least one rescue skill.");
        }
        List<String> validatedSkills = new ArrayList<>();
        for (String skill : skills) {
            if (skill == null || skill.isBlank()) {
                throw new IllegalArgumentException("Rescue skill cannot be empty.");
            }
            String matchedSkill = null;
            for (String validSkill : VALID_SKILLS) {
                if (validSkill.equalsIgnoreCase(skill.trim())) {
                    matchedSkill = validSkill;
                    break;
                }
            }
            if (matchedSkill == null) {
                throw new IllegalArgumentException("Invalid rescue skill: " + skill);
            }
            if (!validatedSkills.contains(matchedSkill)) {
                validatedSkills.add(matchedSkill);
            }
        }
        return validatedSkills;
    }
    private List<String> validateEquipment(List<String> equipment) {
        if (equipment == null) {
            throw new IllegalArgumentException("Equipment list cannot be null.");
        }

        List<String> validated = new ArrayList<>();

        for (String item : equipment) {
            boolean found = false;

            for (String allowed : VALID_EQUIPMENT) {
                if (item != null && allowed.equalsIgnoreCase(item.trim())) {
                    if (!validated.contains(allowed)) {
                        validated.add(allowed);
                    }
                    found = true;
                    break;
                }
            }

            if (!found) {
                throw new IllegalArgumentException("Invalid equipment: " + item);
            }
        }

        return validated;
    }



}
