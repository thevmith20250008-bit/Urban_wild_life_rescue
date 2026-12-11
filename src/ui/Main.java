package ui;

import exception.RescueException;
import service.IncidentManager;

import java.io.IOException;

public class Main {

    public static void main(String[] args) {
        IncidentManager manager = new IncidentManager();

        try {
            manager.loadData("src/data/teams.csv", "src/data/incidents.csv");
            System.out.println("Loaded " + manager.getTeams().size() + " teams and "
                    + manager.getIncidents().size() + " incidents.");
        } catch (IOException e) {
            System.out.println("Could not read the data files: " + e.getMessage());
            return;
        } catch (RescueException e) {
            System.out.println("Problem in the data files: " + e.getMessage());
            return;
        }

        ConsoleMenu menu = new ConsoleMenu(manager);
        menu.run();
    }
}
