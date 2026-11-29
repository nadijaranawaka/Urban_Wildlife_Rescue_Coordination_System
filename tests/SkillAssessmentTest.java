import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import enums.*;
import model.*;
import service.*;
import java.util.*;

public class SkillAssessmentTest {

    @Test
    void injured() {
        RescueIncident incident = TestData.incident("INC001");
        incident.setCondition(IncidentCondition.INJURED);
        assertEquals(List.of("Animal First Aid"), new SkillAssessment().assess(incident));
    }

    @Test
    void trapped() {
        RescueIncident incident = TestData.incident("INC001");
        incident.setCondition(IncidentCondition.TRAPPED);
        assertEquals(List.of("Animal Extraction"), new SkillAssessment().assess(incident));
    }

    @Test
    void displaced() {
        RescueIncident incident = TestData.incident("INC001");
        incident.setCondition(IncidentCondition.DISPLACED);
        assertEquals(List.of("Animal Handling"), new SkillAssessment().assess(incident));
    }

    @Test
    void abandoned() {
        RescueIncident incident = TestData.incident("INC001");
        incident.setCondition(IncidentCondition.ABANDONED);
        assertEquals(List.of("Animal Care"), new SkillAssessment().assess(incident));
    }

    @Test
    void extraSkills() {
        RescueIncident incident = TestData.incident("INC001");
        incident.setSpecialRequirements(List.of("Climbing Equipment", "Water Rescue Equipment"));
        assertEquals(List.of("Animal First Aid", "Climbing", "Swimming"), new SkillAssessment().assess(incident));
    }

}
