import enums.Priority;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import model.*;
import service.*;

public class PriorityAssessmentTest {

    @Test
    void score0() {
        assertEquals(Priority.LOW, new PriorityAssessment().classifyPriority(0, false));
    }

    @Test
    void score3() {
        assertEquals(Priority.LOW, new PriorityAssessment().classifyPriority(3, false));
    }

    @Test
    void score4() {
        assertEquals(Priority.MEDIUM, new PriorityAssessment().classifyPriority(4, false));
    }

    @Test
    void score6() {
        assertEquals(Priority.MEDIUM, new PriorityAssessment().classifyPriority(6, false));
    }

    @Test
    void score7() {
        assertEquals(Priority.HIGH, new PriorityAssessment().classifyPriority(7, false));
    }

    @Test
    void score9() {
        assertEquals(Priority.HIGH, new PriorityAssessment().classifyPriority(9, false));
    }

    @Test
    void score10() {
        assertEquals(Priority.CRITICAL, new PriorityAssessment().classifyPriority(10, false));
    }

    @Test
    void immediateDanger() {
        assertEquals(Priority.CRITICAL, new PriorityAssessment().classifyPriority(2, true));
    }

    @Test
    void negativeScore() {
        assertThrows(IllegalArgumentException.class, () -> new PriorityAssessment().classifyPriority(-1, false));
    }

    @Test
    void calculatePriority() {
        RescueIncident incident = TestData.incident("INC001");
        PriorityAssessment assessment = new PriorityAssessment();
        assertEquals(7, assessment.calculateScore(incident));
        assertEquals(Priority.HIGH, assessment.assess(incident));
    }

}
