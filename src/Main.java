import enums.EnvironmentRisk;
import model.RescueIncident;
import service.IncidentService;
import enums.AnimalType;
import enums.IncidentCondition;
import java.util.List;


public class Main {
    public static void main(String[] args) {
        IncidentService incidentService = new IncidentService();
        AnimalType animalType = AnimalType.BIRD;
        IncidentCondition condition = IncidentCondition.DISPLACED;
        EnvironmentRisk environmentRisk = EnvironmentRisk.LOW;

        RescueIncident incident = incidentService.createIncident(
                animalType,
                condition,
                "Colombo",
                1,
                false,
                environmentRisk,
                List.of("First Aid Required"),
                "0775196167"
        );
        incidentService.getAllIncidents().forEach(System.out::println);

    }

}