package service;

import io.FileManager;
import model.RescueIncident;
import model.RescueTeam;
import java.util.ArrayList;
import exception.RescueException;
import java.io.IOException;
import exception.DuplicateIncidentException;
import exception.InvalidPriorityException;
import exception.MissingEquipmentException;
import exception.TeamUnavailableException;
import model.IncidentStatus;
import exception.InvalidTeamException;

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
        for (RescueIncident incident : incidents) {
            if (incident.getPriority() == null) {
                incident.setPriority(priorityCalculator.calculate(incident));
            }
        }
    }

    public void saveData(String incidentsFile) throws IOException {
        fileManager.saveIncidents(incidentsFile, incidents);
    }

    public void createReport(String reportFile) throws IOException {
        fileManager.generateReport(reportFile, incidents);
    }
    public RescueIncident findIncidentById(String id) {
        for (RescueIncident incident : incidents) {
            if (incident.getIncidentId().equals(id)) {
                return incident;
            }
        }
        return null;
    }

    public String generateIncidentId() {
        int number = incidents.size() + 1;
        String id = "I" + String.format("%03d", number);
        while (findIncidentById(id) != null) {
            number++;
            id = "I" + String.format("%03d", number);
        }
        return id;
    }

    public void reportIncident(RescueIncident incident) throws DuplicateIncidentException, InvalidPriorityException {
        if (findIncidentById(incident.getIncidentId()) != null) {
            throw new DuplicateIncidentException("Incident ID already exists: " + incident.getIncidentId());
        }
        incident.setPriority(priorityCalculator.calculate(incident));
        incidents.add(incident);
    }
    public RescueTeam findSuitableTeam(RescueIncident incident) throws TeamUnavailableException {
        return teamMatcher.findTeam(incident, teams);
    }

    public void assignTeam(RescueIncident incident, RescueTeam team, ArrayList<String> requiredEquipment)
            throws TeamUnavailableException, MissingEquipmentException {
        team.checkRequiredEquipment(requiredEquipment);
        team.assignIncident(incident);
    }
    public void updateStatus(RescueIncident incident, IncidentStatus newStatus) {
        incident.setStatus(newStatus);
        if (newStatus == IncidentStatus.COMPLETED && incident.getAssignedTeam() != null) {
            incident.getAssignedTeam().removeIncident(incident);
        }
    }
    public ArrayList<RescueIncident> getPendingIncidents() {
        ArrayList<RescueIncident> pending = new ArrayList<>();
        for (RescueIncident incident : incidents) {
            if (incident.getStatus() == IncidentStatus.PENDING_ASSIGNMENT) {
                pending.add(incident);
            }
        }
        return pending;
    }
    public synchronized RescueTeam autoAssign(RescueIncident incident)
            throws TeamUnavailableException, MissingEquipmentException {
        RescueTeam team = teamMatcher.findTeam(incident, teams);
        team.checkRequiredEquipment(incident.getRequiredEquipment());
        team.assignIncident(incident);
        return team;
    }
    public RescueTeam findTeamById(String id) {
        for (RescueTeam team : teams) {
            if (team.getTeamId().equals(id)) {
                return team;
            }
        }
        return null;
    }

    public void registerTeam(RescueTeam team) throws InvalidTeamException {
        if (team.getTeamId().isEmpty()) {
            throw new InvalidTeamException("Team ID is required");
        }
        if (team.getMaxSimultaneousIncidents() < 1) {
            throw new InvalidTeamException("Max simultaneous incidents must be at least 1");
        }
        if (team.getAnimalCategories().isEmpty()) {
            throw new InvalidTeamException("Team must handle at least one animal category");
        }
        if (findTeamById(team.getTeamId()) != null) {
            throw new InvalidTeamException("Team ID already exists: " + team.getTeamId());
        }
        teams.add(team);
    }

    public void saveTeams(String teamsFile) throws IOException {
        fileManager.saveTeams(teamsFile, teams);
    }
}
