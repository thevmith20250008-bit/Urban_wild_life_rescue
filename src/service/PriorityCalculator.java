package service;

import exception.InvalidPriorityException;
import model.Animal;
import model.Condition;
import model.PriorityLevel;

public class PriorityCalculator {
    public PriorityLevel calculate(Animal animal, Condition condition) throws InvalidPriorityException {
        if (animal == null || condition == null) {
            throw new InvalidPriorityException("Animal and condition are required to calculate priority");
        }

        int score = animal.getRiskFactor() + getConditionWeight(condition);

        if (score >= 8) {
            return PriorityLevel.CRITICAL;
        } else if (score >= 6) {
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
