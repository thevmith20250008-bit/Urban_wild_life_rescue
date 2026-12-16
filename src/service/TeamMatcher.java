package service;

import exception.TeamUnavailableException;
import model.RescueIncident;
import model.RescueTeam;

import java.util.ArrayList;

public class TeamMatcher {
    public RescueTeam findTeam(RescueIncident incident, ArrayList<RescueTeam> teams) throws TeamUnavailableException {
        for (RescueTeam team : teams) {
            if (team.isAvailable() && team.canHandle(incident.getAnimal())
                    && team.hasSkill(incident.getAnimal().getRequiredSkill())
                    && team.hasAllEquipment(incident.getRequiredEquipment()))  {
                return team;
            }
        }
        throw new TeamUnavailableException("No available team can handle " + incident.getAnimal().getCategory() + " incident " + incident.getIncidentId());
    }
}
