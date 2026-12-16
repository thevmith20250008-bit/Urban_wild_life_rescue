package model;

public class Reptile extends Animal{
    private boolean venomous;

    public Reptile(String species, String description, boolean venomous) {
        super(species, description);
        this.venomous = venomous;
    }

    public boolean isVenomous() {
        return venomous;
    }

    @Override
    public String getCategory() {
        return "Reptile";
    }

    @Override
    public int getRiskFactor() {
        if (venomous) {
            return 4;
        }
        return 2;
    }
    @Override
    public String getRequiredSkill() {
        if (venomous) {
            return "Snake Handling";
        }
        return "";
    }
}
