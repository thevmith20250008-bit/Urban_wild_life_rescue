package io;

import exception.*;
import model.*;
import java.io.*;
import java.util.*;

public class FileManager {
    public ArrayList<RescueTeam> loadTeams(String filePath) throws IOException, InvalidCsvDataException, InvalidTeamException {
        ArrayList<RescueTeam> teams = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            reader.readLine();
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                teams.add(parseTeam(line, lineNumber));
            }
        }
        return teams;
    }
    private RescueTeam parseTeam(String line, int lineNumber) throws InvalidCsvDataException, InvalidTeamException {
        String[] parts = line.split(",", -1);
        if (parts.length != 7) {
            throw new InvalidCsvDataException("Line " + lineNumber + ": expected 7 columns but found " + parts.length);
        }
        try {
            String teamId = parts[0].trim();
            int maxIncidents = Integer.parseInt(parts[1].trim());
            if (teamId.isEmpty()) {
                throw new InvalidTeamException("Line " + lineNumber + ": team ID is missing");
            }
            if (maxIncidents < 1) {
                throw new InvalidTeamException("Line " + lineNumber + ": max incidents must be at least 1");
            }

            RescueTeam team = new RescueTeam(teamId, maxIncidents);
            team.setStatus(TeamStatus.valueOf(parts[2].trim().toUpperCase()));
            for (String category : splitList(parts[3])) {
                team.addAnimalCategory(category);
            }
            for (String skill : splitList(parts[4])) {
                team.addRescueSkill(skill);
            }
            for (String item : splitList(parts[5])) {
                team.addEquipment(new Equipment(item, item, "General"));
            }
            for (String member : splitList(parts[6])) {
                String[] details = member.split(":");
                if (details.length != 3) {
                    throw new InvalidCsvDataException("Line " + lineNumber + ": member must be id:name:speciality");
                }
                team.addMember(new TeamMember(details[0], details[1], details[2]));
            }
            if (team.getAnimalCategories().isEmpty()) {
                throw new InvalidTeamException("Line " + lineNumber + ": team must handle at least one animal category");
            }
            return team;
        } catch (IllegalArgumentException e) {
            throw new InvalidCsvDataException("Line " + lineNumber + ": invalid number or team status");
        }
    }

    private String[] splitList(String value) {
        if (value == null || value.trim().isEmpty()) {
            return new String[0];
        }
        return value.trim().split(";");
    }
    public ArrayList<RescueIncident> loadIncidents(String filePath, ArrayList<RescueTeam> teams)
            throws IOException, InvalidCsvDataException, DuplicateIncidentException,
            InvalidAnimalTypeException, MissingLocationException,InvalidPriorityException {
        ArrayList<RescueIncident> incidents = new ArrayList<>();
        HashSet<String> seenIds = new HashSet<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            reader.readLine();
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                RescueIncident incident = parseIncident(line, lineNumber, teams);
                if (!seenIds.add(incident.getIncidentId())) {
                    throw new DuplicateIncidentException("Duplicate incident ID: " + incident.getIncidentId());
                }
                incidents.add(incident);
            }
        }
        return incidents;
    }

    private RescueIncident parseIncident(String line, int lineNumber, ArrayList<RescueTeam> teams)
            throws InvalidCsvDataException, InvalidAnimalTypeException, MissingLocationException,InvalidPriorityException {
        String[] parts = line.split(",", -1);
        if (parts.length != 15) {
            throw new InvalidCsvDataException("Line " + lineNumber + ": invalid number, condition or status");
        }
        try {
            Animal animal = createAnimal(parts[1].trim(), parts[2].trim(), parts[3].trim(), parts[4].trim());
            Condition condition = Condition.valueOf(parts[5].trim().toUpperCase());
            Reporter reporter = new Reporter(parts[7].trim(), parts[8].trim(), "N/A", "Public");

            RescueIncident incident = new RescueIncident(parts[0].trim(), animal, parts[6].trim(), reporter, condition);

            incident.setNumberOfAnimals(Integer.parseInt(parts[9].trim()));
            incident.setImmediateDanger(Boolean.parseBoolean(parts[10].trim()));
            incident.setSpecialRequirements(parts[11].trim());

            if (!parts[12].trim().isEmpty()) {
                incident.setPriority(readPriority(parts[12].trim(),lineNumber));
            }
            incident.setStatus(IncidentStatus.valueOf(parts[13].trim().toUpperCase()));

            String teamId = parts[14].trim();
            if (!teamId.isEmpty()) {
                for (RescueTeam team : teams) {
                    if (team.getTeamId().equals(teamId)) {
                        incident.setAssignedTeam(team);
                        if (incident.getStatus() != IncidentStatus.COMPLETED) {
                            team.getCurrentIncidents().add(incident);
                        }
                    }
                }
            }
            return incident;
        } catch (IllegalArgumentException e) {
            throw new InvalidCsvDataException("Line " + lineNumber + ": invalid number, condition, priority or status");
        }
    }
    private PriorityLevel readPriority(String text, int lineNumber) throws InvalidPriorityException {
        try {
            return PriorityLevel.valueOf(text.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidPriorityException("Line " + lineNumber + ": invalid priority '" + text + "'");
        }
    }

    private Animal createAnimal(String type, String species, String description, String trait)
            throws InvalidAnimalTypeException {
        boolean flag = Boolean.parseBoolean(trait);
        switch (type.toLowerCase()) {
            case "bird":
                return new Bird(species, description, flag);
            case "mammal":
                return new Mammal(species, description, flag);
            case "reptile":
                return new Reptile(species, description, flag);
            default:
                throw new InvalidAnimalTypeException("Invalid animal type: " + type);
        }
    }
    private static final String INCIDENT_HEADER =
            "incidentId,animalType,species,description,trait,condition,location,reporterName,reporterContact,numberOfAnimals,immediateDanger,specialRequirements,priority,status,teamId";

    public void saveIncidents(String filePath, ArrayList<RescueIncident> incidents) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(INCIDENT_HEADER);
            writer.newLine();
            for (RescueIncident incident : incidents) {
                writer.write(toCsvLine(incident));
                writer.newLine();
            }
        }
    }

    private String toCsvLine(RescueIncident incident) {
        Animal animal = incident.getAnimal();
        String priority = incident.getPriority() == null ? "" : incident.getPriority().name();
        String teamId = incident.getAssignedTeam() == null ? "" : incident.getAssignedTeam().getTeamId();

        return incident.getIncidentId() + ","
                + animal.getCategory() + ","
                + clean(animal.getSpecies()) + ","
                + clean(animal.getDescription()) + ","
                + getTrait(animal) + ","
                + incident.getCondition().name() + ","
                + clean(incident.getLocation()) + ","
                + clean(incident.getReporter().getName()) + ","
                + clean(incident.getReporter().getContactNumber()) + ","
                + incident.getNumberOfAnimals() + ","
                + incident.isImmediateDanger() + ","
                + clean(incident.getSpecialRequirements()) + ","
                + priority + ","
                + incident.getStatus().name() + ","
                + teamId;
    }

    private String getTrait(Animal animal) {
        if (animal instanceof Bird) {
            return String.valueOf(((Bird) animal).canFly());
        } else if (animal instanceof Mammal) {
            return String.valueOf(((Mammal) animal).isLargeBodied());
        } else if (animal instanceof Reptile) {
            return String.valueOf(((Reptile) animal).isVenomous());
        }
        return "false";
    }

    private String clean(String text) {
        return text.replace(",", " ");
    }
    public void generateReport(String filePath, ArrayList<RescueIncident> incidents) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("COMPLETED INCIDENTS");
            writer.newLine();
            int completed = 0;
            for (RescueIncident incident : incidents) {
                if (incident.getStatus() == IncidentStatus.COMPLETED) {
                    writer.write(describe(incident));
                    writer.newLine();
                    completed++;
                }
            }

            writer.newLine();
            writer.write("PENDING INCIDENTS");
            writer.newLine();
            int pending = 0;
            for (RescueIncident incident : incidents) {
                if (incident.getStatus() != IncidentStatus.COMPLETED) {
                    writer.write(describe(incident));
                    writer.newLine();
                    pending++;
                }
            }

            writer.newLine();
            writer.write("Total completed: " + completed + ", total pending: " + pending);
            writer.newLine();
        }
    }

    private String describe(RescueIncident incident) {
        String team = incident.getAssignedTeam() == null ? "none" : incident.getAssignedTeam().getTeamId();
        String priority = incident.getPriority() == null ? "not set" : incident.getPriority().name();
        return incident.getIncidentId() + " | " + incident.getAnimal().getCategory()
                + " | " + incident.getLocation() + " | priority: " + priority
                + " | status: " + incident.getStatus() + " | team: " + team;
    }
    private static final String TEAM_HEADER = "teamId,maxIncidents,status,categories,skills,equipment,members";

    public void saveTeams(String filePath, ArrayList<RescueTeam> teams) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(TEAM_HEADER);
            writer.newLine();
            for (RescueTeam team : teams) {
                ArrayList<String> equipmentNames = new ArrayList<>();
                for (Equipment item : team.getEquipment()) {
                    equipmentNames.add(item.getName());
                }
                ArrayList<String> memberTexts = new ArrayList<>();
                for (TeamMember member : team.getMembers()) {
                    memberTexts.add(member.getMemberId() + ":" + member.getName() + ":" + member.getSpeciality());
                }

                String line = clean(team.getTeamId()) + ","
                        + team.getMaxSimultaneousIncidents() + ","
                        + team.getStatus().name() + ","
                        + joinList(team.getAnimalCategories()) + ","
                        + joinList(team.getRescueSkills()) + ","
                        + joinList(equipmentNames) + ","
                        + joinList(memberTexts);
                writer.write(line);
                writer.newLine();
            }
        }
    }

    private String joinList(ArrayList<String> items) {
        String result = "";
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                result = result + ";";
            }
            result = result + clean(items.get(i));
        }
        return result;
    }
}
