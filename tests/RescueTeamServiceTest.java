import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import model.*;
import service.*;

public class RescueTeamServiceTest {

    @Test
    void registerTeam() {
        RescueTeamService service = new RescueTeamService();
        RescueTeam team = TestData.team("TEAM001", "Colombo");
        service.registerRescueTeam(team);
        assertSame(team, service.findTeamById("TEAM001"));
    }

    @Test
    void duplicateTeam() {
        RescueTeamService service = new RescueTeamService();
        service.registerRescueTeam(TestData.team("TEAM001", "Colombo"));
        assertThrows(IllegalArgumentException.class, () -> service.registerRescueTeam(TestData.team("TEAM001", "Kandy")));
    }

    @Test
    void missingTeam() {
        assertNull(new RescueTeamService().findTeamById("TEAM999"));
    }

}
