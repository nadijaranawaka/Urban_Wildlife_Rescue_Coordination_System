import enums.EnvironmentRisk;
import model.RescueIncident;
import service.IncidentService;
import enums.AnimalType;
import enums.IncidentCondition;
import java.util.List;
import model.RescueTeam;
import service.RescueTeamService;
import enums.TeamStatus;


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

        RescueTeamService teamService = new RescueTeamService();

        RescueTeam team = teamService.createRescueTeam(
                "TEAM001",
                List.of("John", "David"),
                List.of(AnimalType.BIRD, AnimalType.MAMMAL),
                List.of("First Aid", "Animal Rescue"),
                List.of("First Aid Kit", "Rescue Cage"),
                TeamStatus.AVAILABLE,
                5,
                0
        );

        teamService.getAllTeams().forEach(System.out::println);

    }

}