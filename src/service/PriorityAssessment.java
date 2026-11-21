package service;

import model.RescueIncident;
import enums.Priority;

public class PriorityAssessment extends AssessmentService<Priority> {
    public int calculateScore(RescueIncident incident){
        int score = 0;

        if (incident == null) {
            throw new IllegalArgumentException("Incident cannot be null.");
        }

        // Assess animal condition
        switch (incident.getCondition()) {
            case TRAPPED:
                score += 4;
                break;

            case INJURED:
                score += 3;
                break;

            case DISPLACED:
                score += 2;
                break;

            case ABANDONED:
                score += 1;
                break;
        }

        // Assess immediate danger
        if (incident.isImmediateDanger()) {
            score += 4;
        }

        // Assess number of animals
        if (incident.getAnimalCount() == 1){
            score += 1;
        }
        else if(incident.getAnimalCount() <= 5){
            score += 2;
        }
        else {
            score += 3;
        }

        // Assess environmental risk
        switch (incident.getEnvironmentRisk()) {

            case LOW:
                score += 0;
                break;

            case MEDIUM:
                score += 2;
                break;

            case HIGH:
                score += 3;
                break;
        }
        return score;
    }

    // classify priority base on score and danger
    public Priority classifyPriority(int score,boolean immediateDanger){

        if (score < 0) {
            throw new IllegalArgumentException("Score cannot be negative.");
        }
        if (immediateDanger){
            return Priority.CRITICAL;
        }
        else if (score >= 10){
            return Priority.CRITICAL;
        }
        else if(score >= 7){
            return Priority.HIGH;
        }
        else if(score >= 4){
            return Priority.MEDIUM;
        }
        else{
            return Priority.LOW;
        }
    }

    // Final method that connects
    public Priority assessPriority(RescueIncident incident) {
        int score = calculateScore(incident);
        return classifyPriority(score, incident.isImmediateDanger());
    }
    @Override
    public Priority assess(RescueIncident incident) {
        validateIncident(incident);
        return assessPriority(incident);
    }
}
