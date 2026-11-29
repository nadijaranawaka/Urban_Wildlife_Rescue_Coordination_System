import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import model.*;
import service.*;
import java.util.*;
import java.nio.file.*;
import org.junit.jupiter.api.io.TempDir;

public class ReportServiceTest {
    @TempDir
    Path folder;

    @Test
    void reportCounts() throws Exception {
        RescueIncident incident = TestData.incident("INC001");
        Path path = folder.resolve("report.txt");
        new ReportService().generateReport(List.of(incident), path.toString());
        String report = Files.readString(path);
        assertTrue(report.contains("Total Incidents: 1"));
        assertTrue(report.contains("Pending Incidents: 1"));
        assertTrue(report.contains("INC001"));
    }

    @Test
    void emptyReport() throws Exception {
        Path path = folder.resolve("report.txt");
        new ReportService().generateReport(List.of(), path.toString());
        assertTrue(Files.readString(path).contains("Total Incidents: 0"));
    }

}
