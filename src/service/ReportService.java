
package service;

import enums.IncidentStatus;
import model.RescueIncident;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;

public class ReportService {
    private static final Logger logger = Logger.getLogger(ReportService.class.getName());
    public void generateReport(List<RescueIncident> incidents, String filePath)
            throws IOException {

        if (incidents == null) {
            throw new IllegalArgumentException("Incident list cannot be null.");
        }

        int completed = 0;
        int pending = 0;
        int active = 0;

        for (RescueIncident incident : incidents) {
            if (incident.getStatus() == IncidentStatus.COMPLETED) {
                completed++;
            } else if (incident.getStatus() == IncidentStatus.PENDING_ASSIGNMENT) {
                pending++;
            } else {
                active++;
            }
        }
        File reportFile = new File(filePath);
        File folder = reportFile.getParentFile();

        if (folder != null && !folder.exists()) {
            if (!folder.mkdirs()) {
                throw new IOException("Could not create report folder.");
            }
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("========== WILDLIFE RESCUE REPORT ==========");
            writer.newLine();
            writer.write("Total Incidents: " + incidents.size());
            writer.newLine();
            writer.write("Completed Incidents: " + completed);
            writer.newLine();
            writer.write("Pending Incidents: " + pending);
            writer.newLine();
            writer.write("Active Incidents: " + active);
            writer.newLine();

            writeSection(writer, incidents, IncidentStatus.COMPLETED, "COMPLETED INCIDENTS");
            writeSection(writer, incidents, IncidentStatus.PENDING_ASSIGNMENT, "PENDING INCIDENTS");
            writeSection(writer, incidents, IncidentStatus.ASSIGNED, "ASSIGNED INCIDENTS");
            writeSection(writer, incidents, IncidentStatus.IN_PROGRESS, "IN PROGRESS INCIDENTS");
        }
        logger.info("Rescue report generated successfully.");
    }

    private void writeSection(BufferedWriter writer, List<RescueIncident> incidents,
                              IncidentStatus status, String heading) throws IOException {

        writer.newLine();
        writer.write("========== " + heading + " ==========");
        writer.newLine();

        boolean found = false;

        for (RescueIncident incident : incidents) {
            if (incident.getStatus() == status) {
                writer.write(incident.toString());
                writer.newLine();
                found = true;
            }
        }

        if (!found) {
            writer.write("No incidents found.");
            writer.newLine();
        }
    }
}
