package service;

import enums.IncidentStatus;
import model.RescueIncident;
import model.RescueTeam;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.logging.Logger;

public class AssignmentService {

    private final IncidentService incidentService;
    private final RescueTeamService teamService;
    private final AssessmentService<List<String>> skillAssessment = new SkillAssessment();
    private static final Logger logger = Logger.getLogger(AssignmentService.class.getName());

    public AssignmentService(IncidentService incidentService,RescueTeamService teamService) {

        if (incidentService == null || teamService == null) {
            throw new IllegalArgumentException(
                    "IncidentService and RescueTeamService cannot be null.");
        }

        this.incidentService = incidentService;
        this.teamService = teamService;
    }
    public boolean isAnimalCompatible(RescueIncident incident,RescueTeam team) {
        if (incident == null || team == null) {
            throw new IllegalArgumentException(
                    "Incident and rescue team cannot be null.");
        }
        return team.getAnimalCategories()
                .contains(incident.getAnimalType());
    }
    public boolean hasRequiredEquipment(RescueIncident incident, RescueTeam team) {
        if (incident == null || team == null) {
            throw new IllegalArgumentException("Incident and rescue team cannot be null.");
        }
        for (String requirement : incident.getSpecialRequirements()) {
            boolean found = false;
            for (String item : team.getEquipment()) {
                if (item.trim().equalsIgnoreCase(requirement.trim())) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                return false;
            }
        }
        return true;
    }
    public boolean hasRequiredSkills(RescueIncident incident,RescueTeam team) {
        if (incident == null || team == null) {
            throw new IllegalArgumentException(
                    "Incident and rescue team cannot be null.");
        }
        List<String> requiredSkills = skillAssessment.assess(incident);

        return team.getRescueSkills().containsAll(requiredSkills);
    }
    public boolean isTeamAvailable(RescueTeam team) {

        if (team == null) {
            throw new IllegalArgumentException("Rescue team cannot be null.");
        }

        return team.isAvailable();
    }
    public boolean isTeamSuitable(RescueIncident incident,RescueTeam team) {

        if (incident == null || team == null) {
            throw new IllegalArgumentException(
                    "Incident and rescue team cannot be null.");
        }

        return isTeamAvailable(team)
                && isAnimalCompatible(incident, team)
                && hasRequiredEquipment(incident, team)
                && hasRequiredSkills(incident, team);
    }
    public boolean isSameLocation(RescueIncident incident, RescueTeam team) {
        return incident.getLocation().trim()
                .equalsIgnoreCase(team.getOperatingArea().trim());
    }
    public List<RescueTeam> findSuitableTeams(RescueIncident incident) {
        if (incident == null) {
            throw new IllegalArgumentException("Incident cannot be null.");
        }

        List<RescueTeam> suitableTeams = new ArrayList<>();
        for (RescueTeam team : teamService.getAllTeams()) {
            if (isTeamSuitable(incident, team)) {
                suitableTeams.add(team);
            }
        }
        suitableTeams.sort(
                Comparator.comparing((RescueTeam team) -> !isSameLocation(incident, team)).thenComparingInt(RescueTeam::getCurrentWorkload)
        );
        return suitableTeams;
    }
    public synchronized void assignTeam(String incidentId, String teamId) {

        RescueIncident incident = incidentService.findIncidentById(incidentId);
        RescueTeam team = teamService.findTeamById(teamId);

        if (incident == null || team == null) {
            throw new IllegalArgumentException(
                    "Incident or rescue team not found.");
        }
        if (incident.getStatus() != IncidentStatus.PENDING_ASSIGNMENT) {
            throw new IllegalStateException(
                    "Only pending incidents can be assigned.");
        }

        if (!isTeamSuitable(incident, team)) {
            throw new IllegalArgumentException(
                    "Selected rescue team is not suitable for this incident.");
        }
        incident.setAssignedTeam(team);
        incident.setStatus(IncidentStatus.ASSIGNED);
        team.setCurrentWorkload(team.getCurrentWorkload() + 1);
        logger.info("Team " + team.getTeamId() + " assigned to incident " + incident.getIncidentId());

    }
    public synchronized void updateIncidentStatus(String incidentId,IncidentStatus newStatus) {

        RescueIncident incident =
                incidentService.findIncidentById(incidentId);

        if (incident == null) {
            throw new IllegalArgumentException(
                    "Incident not found.");
        }

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "New status cannot be null.");
        }
        IncidentStatus currentStatus = incident.getStatus();

        boolean validTransition =
                (currentStatus == IncidentStatus.ASSIGNED
                        && newStatus == IncidentStatus.IN_PROGRESS)
                        ||
                        (currentStatus == IncidentStatus.IN_PROGRESS
                                && newStatus == IncidentStatus.COMPLETED);

        if (!validTransition) {
            throw new IllegalStateException(
                    "Invalid incident status transition: "
                            + currentStatus + " to " + newStatus);
        }
        if (newStatus == IncidentStatus.COMPLETED) {

            RescueTeam team = incident.getAssignedTeam();

            if (team == null) {
                throw new IllegalStateException(
                        "No rescue team assigned to this incident.");
            }

            if (team.getCurrentWorkload() <= 0) {
                throw new IllegalStateException(
                        "Cannot complete incident: team workload is already zero.");
            }
            team.setCurrentWorkload(team.getCurrentWorkload() - 1);
        }

        incident.setStatus(newStatus);
        logger.info("Incident " + incident.getIncidentId() + " status updated to " + incident.getStatus());
    }

}