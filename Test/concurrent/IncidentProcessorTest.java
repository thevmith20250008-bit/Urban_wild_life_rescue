package concurrent;

import exception.*;
import model.*;
import org.junit.jupiter.api.Test;
import service.IncidentManager;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

public class IncidentProcessorTest {

    @Test
    public void threadsNeverAssignMoreIncidentsThanTheTeamCanHold() throws Exception {
        IncidentManager manager = new IncidentManager();
        RescueTeam team = new RescueTeam("T1", 2);
        team.addAnimalCategory("Bird");
        manager.getTeams().add(team);

        ArrayList<IncidentProcessor> workers = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            Animal animal = new Bird("Crow", "Hurt wing", true);
            Reporter reporter = new Reporter("Amal", "0771234567", "N/A", "Public");
            RescueIncident incident = new RescueIncident("I" + i, animal, "Negombo", reporter, Condition.INJURED);
            manager.reportIncident(incident);
            workers.add(new IncidentProcessor(manager, incident));
        }

        for (IncidentProcessor worker : workers) {
            worker.start();
        }
        for (IncidentProcessor worker : workers) {
            worker.join();
        }

        assertEquals(2, team.getCurrentIncidents().size());
        assertEquals(8, manager.getPendingIncidents().size());
    }
}