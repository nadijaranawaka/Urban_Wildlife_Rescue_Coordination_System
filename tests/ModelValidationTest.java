import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import enums.*;
import model.*;
import java.util.*;

public class ModelValidationTest {

    @Test
    void zeroAnimals() {
        RescueIncident incident = TestData.incident("INC001");
        assertThrows(IllegalArgumentException.class, () -> incident.setAnimalCount(0));
    }

    @Test
    void minimumAnimals() {
        RescueIncident incident = TestData.incident("INC001");
        incident.setAnimalCount(1);
        assertEquals(1, incident.getAnimalCount());
    }

    @Test
    void emptyLocation() {
        assertThrows(IllegalArgumentException.class, () -> new RescueIncident("INC001", AnimalType.BIRD, IncidentCondition.INJURED, "", 1, false, EnvironmentRisk.LOW, List.of(), "0770000000"));
    }

    @Test
    void zeroCapacity() {
        RescueTeam team = TestData.team("TEAM001", "Colombo");
        assertThrows(IllegalArgumentException.class, () -> team.setMaxIncidents(0));
    }

    @Test
    void excessWorkload() {
        RescueTeam team = TestData.team("TEAM001", "Colombo");
        assertThrows(IllegalArgumentException.class, () -> team.setCurrentWorkload(3));
    }

    @Test
    void fullCapacity() {
        RescueTeam team = TestData.team("TEAM001", "Colombo");
        team.setCurrentWorkload(2);
        assertEquals(TeamStatus.UNAVAILABLE, team.getAvailability());
        assertFalse(team.isAvailable());
    }

    @Test
    void unavailableTeam() {
        RescueTeam team = TestData.team("TEAM001", "Colombo");
        team.setAvailability(TeamStatus.UNAVAILABLE);
        assertFalse(team.isAvailable());
    }

}
