import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import enums.*;
import model.*;
import service.*;
import java.util.*;

public class ConcurrentProcessingTest {
    private final IncidentService incidents = new IncidentService();
    private final RescueTeamService teams = new RescueTeamService();
    private final AssignmentService assignment = new AssignmentService(incidents, teams);
    private final ConcurrentProcessingService processor = new ConcurrentProcessingService(assignment, incidents);

    @Test
    void priorityProcessing() {
        List<RescueIncident> records = List.of(TestData.incident("INC001"), TestData.incident("INC002"), TestData.incident("INC003"));
        List<RescueIncident> results = processor.processIncidents(records);
        assertEquals(3, results.size());
        for (RescueIncident incident : results) {
            assertEquals(Priority.HIGH, incident.getPriority());
        }
    }

    @Test
    void registerAll() {
        List<RescueIncident> records = new ArrayList<>();
        for (int i = 1; i <= 30; i++) {
            records.add(TestData.incident(String.format("INC%03d", i)));
        }
        processor.registerIncidentsConcurrently(records);
        assertEquals(30, incidents.getIncidentCount());
        for (RescueIncident incident : records) {
            assertSame(incident, incidents.findIncidentById(incident.getIncidentId()));
        }
    }

    @Test
    void duplicateRejected() {
        List<RescueIncident> records = List.of(TestData.incident("INC001"), TestData.incident("INC001"));
        assertThrows(IllegalArgumentException.class, () -> processor.registerIncidentsConcurrently(records));
        assertEquals(0, incidents.getIncidentCount());
    }

    @Test
    void searchResultsInOrder() {
        RescueTeam team = TestData.team("TEAM001", "Colombo");
        teams.registerRescueTeam(team);
        RescueIncident first = TestData.incident("INC001");
        RescueIncident second = TestData.incident("INC002");
        second.setAnimalType(AnimalType.MAMMAL);
        List<List<RescueTeam>> results = processor.searchTeamsConcurrently(List.of(first, second));
        assertEquals(List.of(team), results.get(0));
        assertTrue(results.get(1).isEmpty());
    }

}
