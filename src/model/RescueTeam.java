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
}
