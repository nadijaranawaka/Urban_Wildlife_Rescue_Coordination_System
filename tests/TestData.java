import enums.*;
import model.*;
import java.util.List;

class TestData {
    static RescueIncident incident(String id) {
        return new RescueIncident(id, AnimalType.BIRD, IncidentCondition.INJURED,
                "Colombo", 3, false, EnvironmentRisk.MEDIUM,
                List.of("First Aid Kit"), "0770000000");
    }

    static RescueTeam team(String id, String area) {
        return new RescueTeam(id, List.of("Alex"), List.of(AnimalType.BIRD),
                List.of("Animal First Aid"), List.of("First Aid Kit"),
                TeamStatus.AVAILABLE, 2, 0, area);
    }
}
