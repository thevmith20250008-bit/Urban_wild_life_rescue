package model;

import exception.MissingLocationException;

public class RescueIncident {
    private String incidentId;
    private Animal animal;
    private String location;
    private Reporter reporter;
    private Condition condition;
    private PriorityLevel priority;
    private IncidentStatus status;
    private RescueTeam assignedTeam;

    public RescueIncident(String incidentId, Animal animal, String location, Reporter reporter, Condition condition) throws MissingLocationException {
        if (location == null || location.trim().isEmpty()) {
            throw new MissingLocationException("Location is required");
        }
        this.incidentId = incidentId;
        this.animal = animal;
        this.location = location;
        this.reporter = reporter;
        this.condition = condition;
        this.status = IncidentStatus.PENDING_ASSIGNMENT;
    }
    public String getIncidentId() {
        return incidentId;
    }
    public Animal getAnimal() {
        return animal;
    }
    public String getLocation() {
        return location;
    }
    public Reporter getReporter() {
        return reporter;
    }
    public Condition getCondition() {
        return condition;
    }
    public PriorityLevel getPriority() {
        return priority;
    }
    public IncidentStatus getStatus() {
        return status;
    }
    public RescueTeam getAssignedTeam() {
        return assignedTeam;
    }

    public void setPriority(PriorityLevel priority) {
        this.priority = priority;
    }
    public void setStatus(IncidentStatus status) {
        this.status = status;
    }
    public void setAssignedTeam(RescueTeam assignedTeam) {
        this.assignedTeam = assignedTeam;
    }
}
