package service;

import model.RescueIncident;
import java.util.ArrayList;
import java.util.List;

public class SkillAssessment extends AssessmentService<List<String>> {

    public List<String> determineRequiredSkills(RescueIncident incident) {
        if (incident == null) {
            throw new IllegalArgumentException("Incident cannot be null.");
        }
        List<String> requiredSkills = new ArrayList<>();
        switch (incident.getCondition()) {
            case INJURED:
                requiredSkills.add("Animal First Aid");
                break;

            case TRAPPED:
                requiredSkills.add("Animal Extraction");
                break;

            case DISPLACED:
                requiredSkills.add("Animal Handling");
                break;

            case ABANDONED:
                requiredSkills.add("Animal Care");
                break;
        }
        for (String requirement : incident.getSpecialRequirements()) {
            if (requirement.equalsIgnoreCase("Climbing Equipment")) {
                requiredSkills.add("Climbing");
            }
            if (requirement.equalsIgnoreCase("Water Rescue Equipment")) {
                requiredSkills.add("Swimming");
            }
        }
        return requiredSkills;
    }
    @Override
    public List<String> assess(RescueIncident incident) {
        validateIncident(incident);
        return determineRequiredSkills(incident);
    }
}

