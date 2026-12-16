package model;

public class Bird extends Animal {
    private boolean canFly;

    public Bird(String species, String description, boolean canFly) {
        super(species, description);
        this.canFly = canFly;
    }
    public boolean canFly() {
        return canFly;
    }

    @Override
    public String getCategory() {
        return "Bird";
    }

    @Override
    public int getRiskFactor() {
        if (canFly) {
            return 1;
        }
        return 2;
    }
    @Override
    public String getRequiredSkill() {
        return "";
    }

}
