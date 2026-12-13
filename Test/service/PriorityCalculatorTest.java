package service;
import exception.*;
import model.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PriorityCalculatorTest {
    private PriorityCalculator calculator = new PriorityCalculator();

    private RescueIncident makeIncident(Animal animal, Condition condition) throws MissingLocationException {
        Reporter reporter = new Reporter("Amal", "0771234567", "N/A", "Public");
        return new RescueIncident("I001", animal, "Negombo", reporter, condition);
    }

    @Test
    public void venomousReptileTrappedInDangerIsCritical() throws Exception {
        RescueIncident incident = makeIncident(new Reptile("Cobra", "In a shop", true), Condition.TRAPPED);
        incident.setImmediateDanger(true);
        assertEquals(PriorityLevel.CRITICAL, calculator.calculate(incident));
    }

    @Test
    public void largeInjuredMammalIsHigh() throws Exception {
        RescueIncident incident = makeIncident(new Mammal("Buffalo", "On road", true), Condition.INJURED);
        assertEquals(PriorityLevel.HIGH, calculator.calculate(incident));
    }

    @Test
    public void injuredFlyingBirdIsMedium() throws Exception {
        RescueIncident incident = makeIncident(new Bird("Crow", "Hurt wing", true), Condition.INJURED);
        assertEquals(PriorityLevel.MEDIUM, calculator.calculate(incident));
    }

    @Test
    public void displacedFlyingBirdIsLow() throws Exception {
        RescueIncident incident = makeIncident(new Bird("Sparrow", "Lost", true), Condition.DISPLACED);
        assertEquals(PriorityLevel.LOW, calculator.calculate(incident));
    }

    @Test
    public void threeOrMoreAnimalsRaisesPriority() throws Exception {
        RescueIncident incident = makeIncident(new Mammal("Squirrel", "Trapped", false), Condition.INJURED);
        assertEquals(PriorityLevel.MEDIUM, calculator.calculate(incident));
        incident.setNumberOfAnimals(3);
        assertEquals(PriorityLevel.HIGH, calculator.calculate(incident));
    }

    @Test
    public void nullIncidentThrowsInvalidPriorityException() {
        assertThrows(InvalidPriorityException.class, () -> calculator.calculate(null));
    }
}
