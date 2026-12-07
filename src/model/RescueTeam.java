package model;

import java.util.ArrayList;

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
}
