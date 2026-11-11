package service;

import model.RescueIncident;
import model.RescueTeam;

import java.util.List;

public class AssignmentService {

    private IncidentService incidentService;
    private RescueTeamService teamService;
    private SkillAssessment skillAssessment = new SkillAssessment();

    public AssignmentService(
            IncidentService incidentService,
            RescueTeamService teamService) {

        this.incidentService = incidentService;
        this.teamService = teamService;
    }
    public boolean isAnimalCompatible(
            RescueIncident incident,
            RescueTeam team) {

        return team.getAnimalCategories()
                .contains(incident.getAnimalType());
    }
    public boolean hasRequiredEquipment(
            RescueIncident incident,
            RescueTeam team) {

        return team.getEquipment().containsAll(incident.getSpecialRequirements());
    }
    public boolean hasRequiredSkills(
            RescueIncident incident,
            RescueTeam team) {

        List<String> requiredSkills =
                skillAssessment.determineRequiredSkills(incident);

        return team.getRescueSkills().containsAll(requiredSkills);
    }

}