import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import enums.*;
import model.*;
import service.*;
import java.util.*;

public class AssignmentServiceTest {
    private final IncidentService incidents = new IncidentService();
    private final RescueTeamService teams = new RescueTeamService();
    private final AssignmentService assignment = new AssignmentService(incidents, teams);

    @Test
    void compatibleTeam() {
        RescueIncident incident = TestData.incident("INC001");
        RescueTeam team = TestData.team("TEAM001", "Colombo");
        assertTrue(assignment.isTeamSuitable(incident, team));
    }

    @Test
    void wrongAnimal() {
        RescueIncident incident = TestData.incident("INC001");
        RescueTeam team = TestData.team("TEAM001", "Colombo");
        team.setAnimalCategories(List.of(AnimalType.REPTILE));
        assertFalse(assignment.isTeamSuitable(incident, team));
    }

    @Test
    void missingEquipment() {
        RescueIncident incident = TestData.incident("INC001");
        RescueTeam team = TestData.team("TEAM001", "Colombo");
        team.setEquipment(List.of());
        assertFalse(assignment.isTeamSuitable(incident, team));
    }

    @Test
    void missingSkill() {
        RescueIncident incident = TestData.incident("INC001");
        RescueTeam team = TestData.team("TEAM001", "Colombo");
        team.setRescueSkills(List.of("Animal Care"));
        assertFalse(assignment.isTeamSuitable(incident, team));
    }

    @Test
    void fullTeam() {
        RescueIncident incident = TestData.incident("INC001");
        RescueTeam team = TestData.team("TEAM001", "Colombo");
        team.setCurrentWorkload(2);
        assertFalse(assignment.isTeamSuitable(incident, team));
    }

    @Test
    void localTeamFirst() {
        RescueIncident incident = TestData.incident("INC001");
        RescueTeam team = TestData.team("TEAM001", "Colombo");
        teams.registerRescueTeam(TestData.team("TEAM002", "Kandy"));
        teams.registerRescueTeam(team);
        assertSame(team, assignment.findSuitableTeams(incident).get(0));
    }

    @Test
    void noSuitableTeam() {
        RescueIncident incident = TestData.incident("INC001");
        RescueTeam team = TestData.team("TEAM001", "Colombo");
        assertTrue(assignment.findSuitableTeams(incident).isEmpty());
        assertEquals(IncidentStatus.PENDING_ASSIGNMENT, incident.getStatus());
    }

    @Test
    void assignAndComplete() {
        RescueIncident incident = TestData.incident("INC001");
        RescueTeam team = TestData.team("TEAM001", "Colombo");
        incidents.reportIncident(incident);
        teams.registerRescueTeam(team);
        assignment.assignTeam("INC001", "TEAM001");
        assertEquals(IncidentStatus.ASSIGNED, incident.getStatus());
        assertEquals(1, team.getCurrentWorkload());
        assignment.updateIncidentStatus("INC001", IncidentStatus.IN_PROGRESS);
        assignment.updateIncidentStatus("INC001", IncidentStatus.COMPLETED);
        assertEquals(IncidentStatus.COMPLETED, incident.getStatus());
        assertEquals(0, team.getCurrentWorkload());
    }

    @Test
    void invalidTransition() {
        RescueIncident incident = TestData.incident("INC001");
        RescueTeam team = TestData.team("TEAM001", "Colombo");
        incidents.reportIncident(incident);
        teams.registerRescueTeam(team);
        assignment.assignTeam("INC001", "TEAM001");
        assertThrows(IllegalStateException.class, () -> assignment.updateIncidentStatus("INC001", IncidentStatus.COMPLETED));
        assertEquals(IncidentStatus.ASSIGNED, incident.getStatus());
        assertEquals(1, team.getCurrentWorkload());
    }

}
