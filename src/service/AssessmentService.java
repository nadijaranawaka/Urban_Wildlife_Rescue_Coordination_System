package service;

import model.RescueIncident;

public abstract class AssessmentService<T> {

    public abstract T assess(RescueIncident incident);

    protected void validateIncident(RescueIncident incident) {
        if (incident == null) {
            throw new IllegalArgumentException("Incident cannot be null.");
        }
    }
}
