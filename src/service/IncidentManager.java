package service;

import io.FileManager;
import model.RescueIncident;
import model.RescueTeam;
import java.util.ArrayList;

public class IncidentManager {
    private ArrayList<RescueIncident> incidents;
    private ArrayList<RescueTeam> teams;
    private PriorityCalculator priorityCalculator;
    private TeamMatcher teamMatcher;
    private FileManager fileManager;

    public IncidentManager() {
        incidents = new ArrayList<>();
        teams = new ArrayList<>();
        priorityCalculator = new PriorityCalculator();
        teamMatcher = new TeamMatcher();
        fileManager = new FileManager();
    }

    public ArrayList<RescueIncident> getIncidents() {
        return incidents;
    }

    public ArrayList<RescueTeam> getTeams() {
        return teams;
    }
}
