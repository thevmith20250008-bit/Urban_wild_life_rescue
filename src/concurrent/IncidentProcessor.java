package concurrent;

import exception.RescueException;
import model.RescueIncident;
import model.RescueTeam;
import service.IncidentManager;

public class IncidentProcessor extends Thread {

    private IncidentManager manager;
    private RescueIncident incident;

    public IncidentProcessor(IncidentManager manager, RescueIncident incident) {
        this.manager = manager;
        this.incident = incident;
    }

    @Override
    public void run() {
        try {
            RescueTeam team = manager.autoAssign(incident);
            System.out.println(getName() + ": " + incident.getIncidentId() + " assigned to team " + team.getTeamId());
        } catch (RescueException e) {
            System.out.println(getName() + ": " + incident.getIncidentId() + " stays pending - " + e.getMessage());
        }
    }
}