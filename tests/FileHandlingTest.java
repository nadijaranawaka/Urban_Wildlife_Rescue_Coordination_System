import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import enums.*;
import model.*;
import storage.*;
import java.util.*;
import java.nio.file.*;
import java.io.IOException;
import org.junit.jupiter.api.io.TempDir;

public class FileHandlingTest {
    @TempDir
    Path folder;

    @Test
    void incidentRoundTrip() throws Exception {
        RescueIncident incident = TestData.incident("INC001");
        incident.setPriority(Priority.HIGH);
        RescueTeam team = TestData.team("TEAM001", "Colombo");
        incident.setAssignedTeam(team);
        incident.setStatus(IncidentStatus.COMPLETED);
        String path = folder.resolve("incidents.csv").toString();
        IncidentFileHandler handler = new IncidentFileHandler();
        handler.saveIncidents(List.of(incident), path);
        RescueIncident loaded = handler.loadIncidents(path, List.of(team)).get(0);
        assertEquals(incident.getIncidentId(), loaded.getIncidentId());
        assertEquals(IncidentStatus.COMPLETED, loaded.getStatus());
        assertSame(team, loaded.getAssignedTeam());
        assertEquals(incident.getSpecialRequirements(), loaded.getSpecialRequirements());
    }

    @Test
    void teamRoundTrip() throws Exception {
        RescueTeam team = TestData.team("TEAM001", "Colombo");
        team.setCurrentWorkload(1);
        String path = folder.resolve("teams.csv").toString();
        RescueTeamFileHandler handler = new RescueTeamFileHandler();
        handler.saveTeams(List.of(team), path);
        RescueTeam loaded = handler.loadTeams(path).get(0);
        assertEquals(1, loaded.getCurrentWorkload());
        assertEquals(TeamStatus.ASSIGNED, loaded.getAvailability());
        assertEquals(team.getEquipment(), loaded.getEquipment());
    }

    @Test
    void invalidIncidentHeader() throws Exception {
        Path path = folder.resolve("invalid.csv");
        Files.writeString(path, "invalid header");
        assertThrows(IOException.class, () -> new IncidentFileHandler().loadIncidents(path.toString(), List.of()));
    }

    @Test
    void invalidTeamHeader() throws Exception {
        Path path = folder.resolve("invalid.csv");
        Files.writeString(path, "invalid header");
        assertThrows(IOException.class, () -> new RescueTeamFileHandler().loadTeams(path.toString()));
    }

}
