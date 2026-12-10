package service;

import io.FileManager;
import model.RescueIncident;
import model.RescueTeam;
import java.util.ArrayList;
import exception.RescueException;
import java.io.IOException;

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
    public void loadData(String teamsFile, String incidentsFile) throws IOException, RescueException {
        teams = fileManager.loadTeams(teamsFile);
        incidents = fileManager.loadIncidents(incidentsFile, teams);
    }

    public void saveData(String incidentsFile) throws IOException {
        fileManager.saveIncidents(incidentsFile, incidents);
    }

    public void createReport(String reportFile) throws IOException {
        fileManager.generateReport(reportFile, incidents);
    }
}
