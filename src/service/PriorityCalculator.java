package service;

import exception.InvalidPriorityException;
import model.Animal;
import model.Condition;
import model.PriorityLevel;
import model.RescueIncident;

public class PriorityCalculator {
    public PriorityLevel calculate(RescueIncident incident) throws InvalidPriorityException {
        if (incident == null) {
            throw new InvalidPriorityException("Incident is required to calculate priority");
        }

        int score = incident.getAnimal().getRiskFactor() + getConditionWeight(incident.getCondition());

        if (incident.isImmediateDanger()) {
            score = score + 2;
        }
        if (incident.getNumberOfAnimals() >= 3) {
            score = score + 1;
        }

        if (score >= 9) {
            return PriorityLevel.CRITICAL;
        } else if (score >= 7) {
            return PriorityLevel.HIGH;
        } else if (score >= 4) {
            return PriorityLevel.MEDIUM;
        }
        return PriorityLevel.LOW;
    }
    private int getConditionWeight(Condition condition) {
        switch (condition) {
            case INJURED:
            case TRAPPED:
                return 3;
            case ABANDONED:
                return 2;
            case DISPLACED:
            default:
                return 1;
        }
    }
}
