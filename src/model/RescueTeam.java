package model;

import java.util.ArrayList;
import exception.TeamUnavailableException;
import exception.MissingEquipmentException;

public class RescueTeam {
    private String teamId;
    private ArrayList<TeamMember> members;
    private ArrayList<String> animalCategories;
    private ArrayList<String> rescueSkills;
    private ArrayList<Equipment> equipment;
    private TeamStatus status;
    private int maxSimultaneousIncidents;
    private ArrayList<RescueIncident> currentIncidents;

    public RescueTeam(String teamId, int maxSimultaneousIncidents) {
        this.teamId = teamId;
        this.maxSimultaneousIncidents = maxSimultaneousIncidents;
        this.members = new ArrayList<>();
        this.animalCategories = new ArrayList<>();
        this.rescueSkills = new ArrayList<>();
        this.equipment = new ArrayList<>();
        this.currentIncidents = new ArrayList<>();
        this.status = TeamStatus.AVAILABLE;
    }
    public String getTeamId() { return teamId; }
    public ArrayList<TeamMember> getMembers() { return members; }
    public ArrayList<String> getAnimalCategories() { return animalCategories; }
    public ArrayList<String> getRescueSkills() { return rescueSkills; }
    public ArrayList<Equipment> getEquipment() { return equipment; }
    public TeamStatus getStatus() { return status; }
    public int getMaxSimultaneousIncidents() { return maxSimultaneousIncidents; }
    public ArrayList<RescueIncident> getCurrentIncidents() { return currentIncidents; }

    public void setStatus(TeamStatus status) { this.status = status; }

    public void addMember(TeamMember member) { members.add(member); }
    public void addAnimalCategory(String category) { animalCategories.add(category); }
    public void addRescueSkill(String skill) { rescueSkills.add(skill); }
    public void addEquipment(Equipment item) { equipment.add(item); }

    public boolean isAvailable() {
        return status == TeamStatus.AVAILABLE && currentIncidents.size() < maxSimultaneousIncidents;
    }

    public boolean canHandle(Animal animal) {
        for (String category : animalCategories) {
            if (category.equalsIgnoreCase(animal.getCategory())) {
                return true;
            }
        }
        return false;
    }
    public void assignIncident(RescueIncident incident) throws TeamUnavailableException {
        if (!isAvailable()) {
            throw new TeamUnavailableException("Team " + teamId + " cannot take more incidents");
        }
        currentIncidents.add(incident);
        incident.setAssignedTeam(this);
        incident.setStatus(IncidentStatus.ASSIGNED);
        if (currentIncidents.size() >= maxSimultaneousIncidents) {
            status = TeamStatus.ASSIGNED;
        }
    }

    public void removeIncident(RescueIncident incident) {
        currentIncidents.remove(incident);
        if (status == TeamStatus.ASSIGNED && currentIncidents.size() < maxSimultaneousIncidents) {
            status = TeamStatus.AVAILABLE;
        }
    }
    public boolean hasEquipment(String equipmentName) {
        for (Equipment item : equipment) {
            if (item.matches(equipmentName)) {
                return true;
            }
        }
        return false;
    }

    public void checkRequiredEquipment(ArrayList<String> required) throws MissingEquipmentException {
        for (String name : required) {
            if (!hasEquipment(name)) {
                throw new MissingEquipmentException("Team " + teamId + " is missing equipment: " + name);
            }
        }
    }
    public boolean hasAllEquipment(ArrayList<String> required) {
        for (String name : required) {
            if (!hasEquipment(name)) {
                return false;
            }
        }
        return true;
    }
    public boolean hasSkill(String skill) {
        if (skill == null || skill.isEmpty()) {
            return true;
        }
        for (String teamSkill : rescueSkills) {
            if (teamSkill.equalsIgnoreCase(skill)) {
                return true;
            }
        }
        return false;
    }
}
