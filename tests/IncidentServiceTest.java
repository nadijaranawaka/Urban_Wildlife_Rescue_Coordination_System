import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import enums.*;
import model.*;
import service.*;
import java.util.*;

public class IncidentServiceTest {

    @Test
    void createUniqueIds() {
        IncidentService service = new IncidentService();
        RescueIncident first = service.createIncident(AnimalType.BIRD, IncidentCondition.INJURED, "Colombo", 3, false, EnvironmentRisk.MEDIUM, List.of(), "0770000000");
        RescueIncident second = service.createIncident(AnimalType.BIRD, IncidentCondition.INJURED, "Colombo", 3, false, EnvironmentRisk.MEDIUM, List.of(), "0770000000");
        assertNotEquals(first.getIncidentId(), second.getIncidentId());
        assertEquals(2, service.getIncidentCount());
        assertEquals(Priority.HIGH, first.getPriority());
    }

    @Test
    void duplicateIncident() {
        IncidentService service = new IncidentService();
        service.reportIncident(TestData.incident("INC001"));
        assertThrows(IllegalArgumentException.class, () -> service.reportIncident(TestData.incident("INC001")));
        assertEquals(1, service.getIncidentCount());
    }

    @Test
    void findIncident() {
        IncidentService service = new IncidentService();
        RescueIncident incident = TestData.incident("INC001");
        service.reportIncident(incident);
        assertSame(incident, service.findIncidentById("INC001"));
        assertNull(service.findIncidentById("INC999"));
    }

}
