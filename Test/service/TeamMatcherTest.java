package service;
import exception.*;
import model.*;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

public class TeamMatcherTest {
    private TeamMatcher matcher = new TeamMatcher();

    private RescueTeam makeTeam(String id, String category) {
        RescueTeam team = new RescueTeam(id, 2);
        team.addAnimalCategory(category);
        return team;
    }

    private RescueIncident makeBirdIncident() throws MissingLocationException {
        Animal animal = new Bird("Crow", "Hurt wing", true);
        Reporter reporter = new Reporter("Amal", "0771234567", "N/A", "Public");
        return new RescueIncident("I001", animal, "Negombo", reporter, Condition.INJURED);
    }

    @Test
    public void findsTeamThatHandlesTheAnimal() throws Exception {
        ArrayList<RescueTeam> teams = new ArrayList<>();
        teams.add(makeTeam("T1", "Reptile"));
        teams.add(makeTeam("T2", "Bird"));
        RescueTeam found = matcher.findTeam(makeBirdIncident(), teams);
        assertEquals("T2", found.getTeamId());
    }

    @Test
    public void skipsUnavailableTeams() throws Exception {
        RescueTeam busy = makeTeam("T1", "Bird");
        busy.setStatus(TeamStatus.UNAVAILABLE);
        ArrayList<RescueTeam> teams = new ArrayList<>();
        teams.add(busy);
        teams.add(makeTeam("T2", "Bird"));
        RescueTeam found = matcher.findTeam(makeBirdIncident(), teams);
        assertEquals("T2", found.getTeamId());
    }

    @Test
    public void throwsWhenNoTeamCanHandleTheAnimal() throws Exception {
        ArrayList<RescueTeam> teams = new ArrayList<>();
        teams.add(makeTeam("T1", "Reptile"));
        RescueIncident incident = makeBirdIncident();
        assertThrows(TeamUnavailableException.class, () -> matcher.findTeam(incident, teams));
    }

    @Test
    public void skipsTeamsWithoutRequiredEquipment() throws Exception {
        RescueTeam withoutLadder = makeTeam("T1", "Bird");
        RescueTeam withLadder = makeTeam("T2", "Bird");
        withLadder.addEquipment(new Equipment("Ladder", "Ladder", "General"));
        ArrayList<RescueTeam> teams = new ArrayList<>();
        teams.add(withoutLadder);
        teams.add(withLadder);

        RescueIncident incident = makeBirdIncident();
        incident.setSpecialRequirements("Ladder");
        assertEquals("T2", matcher.findTeam(incident, teams).getTeamId());
    }
    @Test
    public void skipsTeamsWithoutRequiredSkill() throws Exception {
        RescueTeam noSkill = makeTeam("T1", "Reptile");
        RescueTeam withSkill = makeTeam("T2", "Reptile");
        withSkill.addRescueSkill("Snake Handling");
        ArrayList<RescueTeam> teams = new ArrayList<>();
        teams.add(noSkill);
        teams.add(withSkill);

        Animal cobra = new Reptile("Cobra", "In a shop", true);
        Reporter reporter = new Reporter("Amal", "0771234567", "N/A", "Public");
        RescueIncident incident = new RescueIncident("I001", cobra, "Negombo", reporter, Condition.TRAPPED);
        assertEquals("T2", matcher.findTeam(incident, teams).getTeamId());
    }

    @Test
    public void throwsWhenNoTeamHasTheRequiredSkill() throws Exception {
        ArrayList<RescueTeam> teams = new ArrayList<>();
        teams.add(makeTeam("T1", "Reptile"));

        Animal cobra = new Reptile("Cobra", "In a shop", true);
        Reporter reporter = new Reporter("Amal", "0771234567", "N/A", "Public");
        RescueIncident incident = new RescueIncident("I001", cobra, "Negombo", reporter, Condition.TRAPPED);
        assertThrows(TeamUnavailableException.class, () -> matcher.findTeam(incident, teams));
    }
}
