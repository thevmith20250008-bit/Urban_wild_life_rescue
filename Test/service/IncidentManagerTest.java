package service;
import exception.*;
import model.*;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

public class IncidentManagerTest {
    private IncidentManager manager = new IncidentManager();

    private RescueIncident makeIncident(String id) throws MissingLocationException {
        Animal animal = new Bird("Crow", "Hurt wing", true);
        Reporter reporter = new Reporter("Amal", "0771234567", "N/A", "Public");
        return new RescueIncident(id, animal, "Negombo", reporter, Condition.INJURED);
    }

    private RescueTeam makeTeam(String id) {
        RescueTeam team = new RescueTeam(id, 1);
        team.addAnimalCategory("Bird");
        return team;
    }

    @Test
    public void reportedIncidentGetsAPriorityAndIsStored() throws Exception {
        RescueIncident incident = makeIncident("I001");
        manager.reportIncident(incident);
        assertEquals(1, manager.getIncidents().size());
        assertNotNull(incident.getPriority());
    }

    @Test
    public void duplicateIncidentIdIsRejected() throws Exception {
        manager.reportIncident(makeIncident("I001"));
        RescueIncident duplicate = makeIncident("I001");
        assertThrows(DuplicateIncidentException.class, () -> manager.reportIncident(duplicate));
        assertEquals(1, manager.getIncidents().size());
    }

    @Test
    public void generatedIdsAreUnique() throws Exception {
        assertEquals("I001", manager.generateIncidentId());
        manager.reportIncident(makeIncident("I001"));
        assertEquals("I002", manager.generateIncidentId());
    }

    @Test
    public void missingLocationIsRejected() {
        Animal animal = new Bird("Crow", "Hurt wing", true);
        Reporter reporter = new Reporter("Amal", "0771234567", "N/A", "Public");
        assertThrows(MissingLocationException.class,
                () -> new RescueIncident("I001", animal, "  ", reporter, Condition.INJURED));
    }

    @Test
    public void assigningWithoutRequiredEquipmentIsRefused() throws Exception {
        RescueTeam team = makeTeam("T1");
        RescueIncident incident = makeIncident("I001");
        ArrayList<String> required = new ArrayList<>();
        required.add("Snake Tongs");
        assertThrows(MissingEquipmentException.class, () -> manager.assignTeam(incident, team, required));
        assertEquals(IncidentStatus.PENDING_ASSIGNMENT, incident.getStatus());
    }

    @Test
    public void completingAnIncidentFreesTheTeam() throws Exception {
        RescueTeam team = makeTeam("T1");
        manager.getTeams().add(team);
        RescueIncident incident = makeIncident("I001");
        manager.reportIncident(incident);

        manager.autoAssign(incident);
        assertEquals(IncidentStatus.ASSIGNED, incident.getStatus());
        assertFalse(team.isAvailable());

        manager.updateStatus(incident, IncidentStatus.COMPLETED);
        assertTrue(team.isAvailable());
    }

    @Test
    public void pendingListOnlyHoldsPendingIncidents() throws Exception {
        RescueTeam team = makeTeam("T1");
        manager.getTeams().add(team);
        RescueIncident first = makeIncident("I001");
        RescueIncident second = makeIncident("I002");
        manager.reportIncident(first);
        manager.reportIncident(second);
        manager.autoAssign(first);

        assertEquals(1, manager.getPendingIncidents().size());
        assertEquals("I002", manager.getPendingIncidents().get(0).getIncidentId());
    }

    @Test
    public void registeringDuplicateTeamIsRejected() throws Exception {
        manager.registerTeam(makeTeam("T1"));
        assertThrows(InvalidTeamException.class, () -> manager.registerTeam(makeTeam("T1")));
    }

    @Test
    public void teamWithoutCategoriesIsRejected() {
        RescueTeam team = new RescueTeam("T9", 1);
        assertThrows(InvalidTeamException.class, () -> manager.registerTeam(team));
    }
}
