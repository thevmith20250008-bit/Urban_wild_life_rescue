package ui;

import service.IncidentManager;

import java.io.IOException;
import java.util.Scanner;
import exception.*;
import model.*;
import java.util.*;
import concurrent.IncidentProcessor;


public class ConsoleMenu {

    private static final String INCIDENTS_FILE = "src/data/incidents.csv";
    private static final String REPORT_FILE = "src/data/report.txt";
    private static final String TEAMS_FILE = "src/data/teams.csv";

    private IncidentManager manager;
    private Scanner scanner;

    public ConsoleMenu(IncidentManager manager) {
        this.manager = manager;
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1:
                    reportIncident();
                    break;
                case 2:
                    viewAllIncidents();
                    break;
                case 3:
                    viewPendingIncidents();
                    break;
                case 4:
                    findAndAssignTeam();
                    break;
                case 5:
                    updateIncidentStatus();
                    break;
                case 6:
                    generateReport();
                    break;
                case 7:
                    processPendingConcurrently();
                    break;
                case 8:
                    registerTeam();
                    break;
                case 0:
                    saveChanges();
                    System.out.println("Data saved. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice, try again.");
                    break;
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("=-=-=-=-= Urban Wildlife Rescue System =-=-=-=-=");
        System.out.println("1.Report new incident");
        System.out.println("2.View all incidents");
        System.out.println("3.View pending incidents");
        System.out.println("4.Find and assign a team");
        System.out.println("5.Update incident status");
        System.out.println("6.Generate report");
        System.out.println("7. Auto-assign all pending incidents (threads)");
        System.out.println("8. Register new rescue team");
        System.out.println("0.Save and exit");
    }

    private String readText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            String text = readText(prompt);
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    private boolean readYesNo(String prompt) {
        while (true) {
            String text = readText(prompt + " (y/n): ").toLowerCase();
            if (text.equals("y")) {
                return true;
            }
            if (text.equals("n")) {
                return false;
            }
            System.out.println("Please type y or n.");
        }
    }

    private void saveChanges() {
        try {
            manager.saveData(INCIDENTS_FILE);
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }
    private void reportIncident() {
        System.out.println("--- Report New Incident ---");
        try {
            System.out.println("Animal type: 1 = Bird, 2 = Mammal, 3 = Reptile");
            int typeChoice = readInt("Choose animal type: ");
            String species = readRequiredText(("Species (e.g. Crow): "));
            String description = readRequiredText("Short description: ");
            Animal animal = createAnimal(typeChoice, species, description);

            Condition condition = readCondition();
            String location = readText("Location: ");
            int count = readInt("Number of animals: ");
            if (count < 1) {
                System.out.println("Number of animals must be at least 1.");
                return;
            }
            boolean danger = readYesNo("Is there immediate danger?");
            String special = readText("Special requirements (separate with ; or leave blank): ");
            String reporterName = readRequiredText("Reporter name: ");
            String reporterPhone = readRequiredText("Reporter phone: ");

            Reporter reporter = new Reporter(reporterName, reporterPhone, "N/A", "Public");
            String id = manager.generateIncidentId();
            RescueIncident incident = new RescueIncident(id, animal, location, reporter, condition);
            incident.setNumberOfAnimals(count);
            incident.setImmediateDanger(danger);
            incident.setSpecialRequirements(special);

            manager.reportIncident(incident);
            System.out.println("Incident reported. ID: " + id + ", priority: " + incident.getPriority());
            saveChanges();
        } catch (RescueException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private Animal createAnimal(int typeChoice, String species, String description) throws InvalidAnimalTypeException {
        if (typeChoice == 1) {
            boolean canFly = readYesNo("Can the bird fly?");
            return new Bird(species, description, canFly);
        } else if (typeChoice == 2) {
            boolean largeBodied = readYesNo("Is the mammal large-bodied?");
            return new Mammal(species, description, largeBodied);
        } else if (typeChoice == 3) {
            boolean venomous = readYesNo("Is the reptile venomous?");
            return new Reptile(species, description, venomous);
        }
        throw new InvalidAnimalTypeException("Invalid animal type choice: " + typeChoice);
    }

    private Condition readCondition() {
        while (true) {
            System.out.println("Condition: 1 = Injured, 2 = Trapped, 3 = Displaced, 4 = Abandoned");
            int choice = readInt("Choose condition: ");
            if (choice == 1) {
                return Condition.INJURED;
            } else if (choice == 2) {
                return Condition.TRAPPED;
            } else if (choice == 3) {
                return Condition.DISPLACED;
            } else if (choice == 4) {
                return Condition.ABANDONED;
            }
            System.out.println("Please choose 1 to 4.");
        }
    }
    private void viewAllIncidents() {
        ArrayList<RescueIncident> incidents = manager.getIncidents();
        if (incidents.isEmpty()) {
            System.out.println("No incidents found.");
            return;
        }
        System.out.println("--- All Incidents ---");
        for (RescueIncident incident : incidents) {
            printIncident(incident);
        }
    }

    private void viewPendingIncidents() {
        ArrayList<RescueIncident> pending = manager.getPendingIncidents();
        if (pending.isEmpty()) {
            System.out.println("No pending incidents.");
            return;
        }
        System.out.println("--- Pending Incidents (most urgent first) ---");
        for (PriorityLevel level : PriorityLevel.values()) {
            for (RescueIncident incident : pending) {
                if (incident.getPriority() == level) {
                    printIncident(incident);
                }
            }
        }
    }

    private void printIncident(RescueIncident incident) {
        String team = "none";
        if (incident.getAssignedTeam() != null) {
            team = incident.getAssignedTeam().getTeamId();
        }
        String priority = "not set";
        if (incident.getPriority() != null) {
            priority = incident.getPriority().toString();
        }
        System.out.println(incident.getIncidentId() + " | " + incident.getAnimal().getSpecies()
                + " (" + incident.getAnimal().getCategory() + ") | " + incident.getLocation()
                + " | " + incident.getCondition() + " | priority: " + priority
                + " | status: " + incident.getStatus() + " | team: " + team);
    }
    private void findAndAssignTeam() {
        String id = readText("Enter incident ID: ");
        RescueIncident incident = manager.findIncidentById(id);
        if (incident == null) {
            System.out.println("No incident found with that ID.");
            return;
        }
        if (incident.getStatus() != IncidentStatus.PENDING_ASSIGNMENT) {
            System.out.println("This incident already has a team or is finished.");
            return;
        }

        try {
            RescueTeam team = manager.findSuitableTeam(incident);
            System.out.println("Suitable team found: " + team.getTeamId());
            boolean confirm = readYesNo("Assign this team?");
            if (confirm) {
                manager.assignTeam(incident, team, incident.getRequiredEquipment());
                System.out.println("Team " + team.getTeamId() + " assigned to " + incident.getIncidentId());
                saveChanges();
            }
        } catch (TeamUnavailableException e) {
            System.out.println("No team available. The incident stays in Pending Assignment.");
        } catch (MissingEquipmentException e) {
            System.out.println("Cannot assign: " + e.getMessage());
        }
    }
    private void updateIncidentStatus() {
        String id = readText("Enter incident ID: ");
        RescueIncident incident = manager.findIncidentById(id);
        if (incident == null) {
            System.out.println("No incident found with that ID.");
            return;
        }
        if (incident.getAssignedTeam() == null) {
            System.out.println("Assign a team to this incident first.");
            return;
        }
        if (incident.getStatus() == IncidentStatus.COMPLETED) {
            System.out.println("This incident is already completed.");
            return;
        }

        System.out.println("New status: 1 = In progress, 2 = Completed");
        int choice = readInt("Choose: ");
        if (choice == 1) {
            manager.updateStatus(incident, IncidentStatus.IN_PROGRESS);
        } else if (choice == 2) {
            manager.updateStatus(incident, IncidentStatus.COMPLETED);
        } else {
            System.out.println("Invalid choice.");
            return;
        }
        System.out.println("Status updated to " + incident.getStatus());
        saveChanges();
    }
    private void generateReport() {
        try {
            manager.createReport(REPORT_FILE);
            System.out.println("Report saved to " + REPORT_FILE);
        } catch (IOException e) {
            System.out.println("Could not write the report: " + e.getMessage());
        }
    }
    private void processPendingConcurrently() {
        ArrayList<RescueIncident> pending = manager.getPendingIncidents();
        if (pending.isEmpty()) {
            System.out.println("No pending incidents.");
            return;
        }

        ArrayList<IncidentProcessor> workers = new ArrayList<>();
        for (PriorityLevel level : PriorityLevel.values()) {
            for (RescueIncident incident : pending) {
                if (incident.getPriority() == level) {
                    IncidentProcessor worker = new IncidentProcessor(manager, incident);
                    workers.add(worker);
                    worker.start();
                }
            }
        }

        for (IncidentProcessor worker : workers) {
            try {
                worker.join();
            } catch (InterruptedException e) {
                System.out.println("A worker was interrupted.");
            }
        }
        System.out.println("All pending incidents processed.");
        saveChanges();
    }
    private String readRequiredText(String prompt) {
        while (true) {
            String text = readText(prompt);
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("This cannot be empty.");
        }
    }

    private void registerTeam() {
        System.out.println("--- Register Rescue Team ---");
        String teamId = readRequiredText("Team ID: ");
        int max = readInt("Max simultaneous incidents: ");
        RescueTeam team = new RescueTeam(teamId, max);

        String categories = readRequiredText("Animal categories (e.g. Bird;Mammal): ");
        for (String category : categories.split(";")) {
            team.addAnimalCategory(category.trim());
        }

        String skills = readText("Rescue skills (separate with ; or leave blank): ");
        if (!skills.isEmpty()) {
            for (String skill : skills.split(";")) {
                team.addRescueSkill(skill.trim());
            }
        }

        String equipment = readText("Equipment (separate with ; or leave blank): ");
        if (!equipment.isEmpty()) {
            for (String item : equipment.split(";")) {
                team.addEquipment(new Equipment(item.trim(), item.trim(), "General"));
            }
        }

        while (readYesNo("Add a team member?")) {
            String memberId = readRequiredText("Member ID: ");
            String memberName = readRequiredText("Member name: ");
            String speciality = readRequiredText("Speciality: ");
            team.addMember(new TeamMember(memberId, memberName, speciality));
        }

        try {
            manager.registerTeam(team);
            manager.saveTeams(TEAMS_FILE);
            System.out.println("Team " + teamId + " registered and saved.");
        } catch (InvalidTeamException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Could not save teams: " + e.getMessage());
        }
    }
}
