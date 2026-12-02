
package service;

import enums.AnimalType;
import enums.TeamStatus;
import model.RescueTeam;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class RescueTeamService {
    private static final Logger logger = Logger.getLogger(RescueTeamService.class.getName());

    // Stores all registered rescue teams
    private List<RescueTeam> rescueTeams = new ArrayList<>();

    // Registers a rescue team after checking for null values and duplicate IDs
    public void registerRescueTeam(RescueTeam team) {

        if (team == null) {
            throw new IllegalArgumentException("Rescue team cannot be null.");
        }

        if (findTeamById(team.getTeamId()) != null) {
            logger.warning("Duplicate team ID: " + team.getTeamId());
            throw new IllegalArgumentException(
                    "A team with this ID already exists."
            );
        }

        rescueTeams.add(team);
        logger.info("Rescue team registered: " + team.getTeamId());
    }

    // Creates a new rescue team and registers it in the system
    public RescueTeam createRescueTeam(
            String teamId,
            List<String> teamMembers,
            List<AnimalType> animalCategories,
            List<String> rescueSkills,
            List<String> equipment,
            TeamStatus availability,
            int maxIncidents,
            int currentWorkload,
            String operatingArea
    ) {

        RescueTeam team = new RescueTeam(
                teamId,
                teamMembers,
                animalCategories,
                rescueSkills,
                equipment,
                availability,
                maxIncidents,
                currentWorkload,
                operatingArea
        );

        registerRescueTeam(team);

        return team;
    }

    // Searches for a rescue team using its unique team ID
    // Returns the matching team or null if no team is found
    public RescueTeam findTeamById(String teamId) {
        if (teamId == null || teamId.isBlank()) {
            throw new IllegalArgumentException("Team ID cannot be empty.");
        }
        for (RescueTeam team : rescueTeams) {
            if (team.getTeamId().equalsIgnoreCase(teamId.trim())) {
                return team;
            }
        }
        return null;
    }

    // Returns a copy of the registered teams list
    public List<RescueTeam> getAllTeams() {
        return new ArrayList<>(rescueTeams);
    }

    public void loadTeams(List<RescueTeam> loadedTeams) {
        for (RescueTeam team : loadedTeams) {
            registerRescueTeam(team);
        }
    }
}
