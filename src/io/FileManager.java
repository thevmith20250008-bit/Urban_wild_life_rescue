package io;

import exception.InvalidCsvDataException;
import model.Equipment;
import model.RescueTeam;
import model.TeamMember;
import model.TeamStatus;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class FileManager {
    public ArrayList<RescueTeam> loadTeams(String filePath) throws IOException, InvalidCsvDataException {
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

    private RescueTeam parseTeam(String line, int lineNumber) throws InvalidCsvDataException {
        String[] parts = line.split(",", -1);
        if (parts.length != 7) {
            throw new InvalidCsvDataException("Line " + lineNumber + ": expected 7 columns but found " + parts.length);
        }
        try {
            RescueTeam team = new RescueTeam(parts[0].trim(), Integer.parseInt(parts[1].trim()));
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
}
