package model;
import exception.*;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

public class RescueTeamTest {
    private RescueTeam makeTeam(int max) {
        RescueTeam team = new RescueTeam("T1", max);
        team.addAnimalCategory("Bird");
        team.addEquipment(new Equipment("Ladder", "Ladder", "General"));
        return team;
    }

    private RescueIncident makeIncident(String id) throws MissingLocationException {
        Animal animal = new Bird("Crow", "Hurt wing", true);
        Reporter reporter = new Reporter("Amal", "0771234567", "N/A", "Public");
        return new RescueIncident(id, animal, "Negombo", reporter, Condition.INJURED);
    }

    @Test
    public void newTeamIsAvailable() {
        assertTrue(makeTeam(1).isAvailable());
    }

    @Test
    public void teamHandlesOnlyItsCategories() {
        RescueTeam team = makeTeam(1);
        assertTrue(team.canHandle(new Bird("Crow", "Hurt wing", true)));
        assertFalse(team.canHandle(new Reptile("Cobra", "In a shop", true)));
    }

    @Test
    public void assigningIncidentUpdatesIncidentAndTeam() throws Exception {
        RescueTeam team = makeTeam(2);
        RescueIncident incident = makeIncident("I001");
        team.assignIncident(incident);
        assertEquals(IncidentStatus.ASSIGNED, incident.getStatus());
        assertEquals(team, incident.getAssignedTeam());
        assertEquals(1, team.getCurrentIncidents().size());
        assertTrue(team.isAvailable());
    }

    @Test
    public void fullTeamBecomesAssigned() throws Exception {
        RescueTeam team = makeTeam(1);
        team.assignIncident(makeIncident("I001"));
        assertEquals(TeamStatus.ASSIGNED, team.getStatus());
        assertFalse(team.isAvailable());
    }

    @Test
    public void fullTeamRefusesAnotherIncident() throws Exception {
        RescueTeam team = makeTeam(1);
        team.assignIncident(makeIncident("I001"));
        RescueIncident second = makeIncident("I002");
        assertThrows(TeamUnavailableException.class, () -> team.assignIncident(second));
    }

    @Test
    public void unavailableTeamRefusesIncident() throws Exception {
        RescueTeam team = makeTeam(2);
        team.setStatus(TeamStatus.UNAVAILABLE);
        RescueIncident incident = makeIncident("I001");
        assertThrows(TeamUnavailableException.class, () -> team.assignIncident(incident));
    }

    @Test
    public void removingIncidentFreesTeam() throws Exception {
        RescueTeam team = makeTeam(1);
        RescueIncident incident = makeIncident("I001");
        team.assignIncident(incident);
        team.removeIncident(incident);
        assertEquals(0, team.getCurrentIncidents().size());
        assertTrue(team.isAvailable());
    }

    @Test
    public void missingEquipmentThrowsException() {
        RescueTeam team = makeTeam(1);
        ArrayList<String> required = new ArrayList<>();
        required.add("Snake Tongs");
        assertThrows(MissingEquipmentException.class, () -> team.checkRequiredEquipment(required));
        assertFalse(team.hasAllEquipment(required));
    }

    @Test
    public void teamWithEquipmentPassesTheCheck() throws Exception {
        RescueTeam team = makeTeam(1);
        ArrayList<String> required = new ArrayList<>();
        required.add("ladder");
        team.checkRequiredEquipment(required);
        assertTrue(team.hasAllEquipment(required));
    }
}
