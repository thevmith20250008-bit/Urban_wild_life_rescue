package io;
import exception.*;
import model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

public class FileManagerTest {
    @TempDir
    Path tempDir;

    private FileManager fileManager = new FileManager();

    private static final String TEAM_HEADER = "teamId,maxIncidents,status,categories,skills,equipment,members";
    private static final String INCIDENT_HEADER = "incidentId,animalType,species,description,trait,condition,location,reporterName,reporterContact,numberOfAnimals,immediateDanger,specialRequirements,priority,status,teamId";
    private static final String GOOD_TEAM = "T1,2,AVAILABLE,Bird;Mammal,Climbing,Ladder;Animal Carrier,M1:Nimal:Birds";
    private static final String GOOD_INCIDENT = "I001,Bird,Crow,Injured wing,true,INJURED,Negombo Town,Amal,0771234567,2,true,Ladder,HIGH,ASSIGNED,T1";

    private String writeFile(String name, String... lines) throws IOException {
        Path file = tempDir.resolve(name);
        Files.write(file, Arrays.asList(lines));
        return file.toString();
    }

    @Test
    public void loadsAllTeamColumns() throws Exception {
        String path = writeFile("teams.csv", TEAM_HEADER, GOOD_TEAM);
        ArrayList<RescueTeam> teams = fileManager.loadTeams(path);
        assertEquals(1, teams.size());
        assertEquals("T1", teams.get(0).getTeamId());
        assertEquals(2, teams.get(0).getMaxSimultaneousIncidents());
        assertEquals(2, teams.get(0).getAnimalCategories().size());
        assertEquals(2, teams.get(0).getEquipment().size());
        assertEquals(1, teams.get(0).getMembers().size());
    }

    @Test
    public void teamRowWithWrongColumnCountIsRejected() throws Exception {
        String path = writeFile("teams.csv", TEAM_HEADER, "T1,2,AVAILABLE");
        assertThrows(InvalidCsvDataException.class, () -> fileManager.loadTeams(path));
    }

    @Test
    public void teamWithZeroMaxIncidentsIsRejected() throws Exception {
        String path = writeFile("teams.csv", TEAM_HEADER, "T1,0,AVAILABLE,Bird,Climbing,Ladder,M1:Nimal:Birds");
        assertThrows(InvalidTeamException.class, () -> fileManager.loadTeams(path));
    }

    @Test
    public void teamWithBadStatusIsRejected() throws Exception {
        String path = writeFile("teams.csv", TEAM_HEADER, "T1,2,SLEEPING,Bird,Climbing,Ladder,M1:Nimal:Birds");
        assertThrows(InvalidCsvDataException.class, () -> fileManager.loadTeams(path));
    }

    @Test
    public void loadsIncidentAndLinksItToItsTeam() throws Exception {
        String teamPath = writeFile("teams.csv", TEAM_HEADER, GOOD_TEAM);
        String incidentPath = writeFile("incidents.csv", INCIDENT_HEADER, GOOD_INCIDENT);
        ArrayList<RescueTeam> teams = fileManager.loadTeams(teamPath);
        ArrayList<RescueIncident> incidents = fileManager.loadIncidents(incidentPath, teams);

        assertEquals(1, incidents.size());
        RescueIncident incident = incidents.get(0);
        assertEquals("Crow", incident.getAnimal().getSpecies());
        assertEquals(2, incident.getNumberOfAnimals());
        assertTrue(incident.isImmediateDanger());
        assertEquals(PriorityLevel.HIGH, incident.getPriority());
        assertEquals(IncidentStatus.ASSIGNED, incident.getStatus());
        assertEquals("T1", incident.getAssignedTeam().getTeamId());
    }

    @Test
    public void unknownAnimalTypeIsRejected() throws Exception {
        String path = writeFile("incidents.csv", INCIDENT_HEADER,
                "I001,Fish,Goldfish,Out of water,true,INJURED,Negombo,Amal,0771234567,1,false,,LOW,PENDING_ASSIGNMENT,");
        assertThrows(InvalidAnimalTypeException.class, () -> fileManager.loadIncidents(path, new ArrayList<>()));
    }

    @Test
    public void duplicateIncidentIdsInFileAreRejected() throws Exception {
        String path = writeFile("incidents.csv", INCIDENT_HEADER, GOOD_INCIDENT, GOOD_INCIDENT);
        ArrayList<RescueTeam> teams = fileManager.loadTeams(writeFile("teams.csv", TEAM_HEADER, GOOD_TEAM));
        assertThrows(DuplicateIncidentException.class, () -> fileManager.loadIncidents(path, teams));
    }

    @Test
    public void incidentRowWithWrongColumnCountIsRejected() throws Exception {
        String path = writeFile("incidents.csv", INCIDENT_HEADER, "I001,Bird,Crow");
        assertThrows(InvalidCsvDataException.class, () -> fileManager.loadIncidents(path, new ArrayList<>()));
    }

    @Test
    public void savingThenLoadingKeepsTheData() throws Exception {
        ArrayList<RescueTeam> teams = fileManager.loadTeams(writeFile("teams.csv", TEAM_HEADER, GOOD_TEAM));
        ArrayList<RescueIncident> original = fileManager.loadIncidents(
                writeFile("incidents.csv", INCIDENT_HEADER, GOOD_INCIDENT), teams);

        String savedPath = tempDir.resolve("saved.csv").toString();
        fileManager.saveIncidents(savedPath, original);

        ArrayList<RescueTeam> freshTeams = fileManager.loadTeams(writeFile("teams2.csv", TEAM_HEADER, GOOD_TEAM));
        ArrayList<RescueIncident> reloaded = fileManager.loadIncidents(savedPath, freshTeams);

        assertEquals(original.size(), reloaded.size());
        RescueIncident a = original.get(0);
        RescueIncident b = reloaded.get(0);
        assertEquals(a.getIncidentId(), b.getIncidentId());
        assertEquals(a.getAnimal().getSpecies(), b.getAnimal().getSpecies());
        assertEquals(a.getNumberOfAnimals(), b.getNumberOfAnimals());
        assertEquals(a.isImmediateDanger(), b.isImmediateDanger());
        assertEquals(a.getSpecialRequirements(), b.getSpecialRequirements());
        assertEquals(a.getPriority(), b.getPriority());
        assertEquals(a.getStatus(), b.getStatus());
        assertEquals(a.getAssignedTeam().getTeamId(), b.getAssignedTeam().getTeamId());
    }

    @Test
    public void readingAMissingFileThrowsIOException() {
        assertThrows(IOException.class, () -> fileManager.loadTeams("no/such/folder/teams.csv"));
    }

    @Test
    public void writingToAMissingFolderThrowsIOException() {
        assertThrows(IOException.class,
                () -> fileManager.saveIncidents("no/such/folder/out.csv", new ArrayList<>()));
    }

    @Test
    public void reportContainsCompletedAndPendingSections() throws Exception {
        ArrayList<RescueTeam> teams = fileManager.loadTeams(writeFile("teams.csv", TEAM_HEADER, GOOD_TEAM));
        ArrayList<RescueIncident> incidents = fileManager.loadIncidents(
                writeFile("incidents.csv", INCIDENT_HEADER, GOOD_INCIDENT), teams);

        String reportPath = tempDir.resolve("report.txt").toString();
        fileManager.generateReport(reportPath, incidents);
        String text = Files.readString(Path.of(reportPath));

        assertTrue(text.contains("COMPLETED INCIDENTS"));
        assertTrue(text.contains("PENDING INCIDENTS"));
        assertTrue(text.contains("Total completed: 0, total pending: 1"));
    }
    @Test
    public void invalidPriorityInFileIsRejected() throws Exception {
        String path = writeFile("incidents.csv", INCIDENT_HEADER,
                "I001,Bird,Crow,Injured wing,true,INJURED,Negombo,Amal,0771234567,1,false,,URGENT,PENDING_ASSIGNMENT,");
        assertThrows(InvalidPriorityException.class, () -> fileManager.loadIncidents(path, new ArrayList<>()));
    }
}
