package model;

public class Mammal extends Animal{
    private boolean largeBodied;

    public Mammal(String species, String description, boolean largeBodied) {
        super(species, description);
        this.largeBodied = largeBodied;
    }

    public boolean isLargeBodied() {
        return largeBodied;
    }

    @Override
    public String getCategory() {
        return "Mammal";
    }

    @Override
    public int getRiskFactor() {
        if (largeBodied) {
            return 5;
        }
        return 3;
    }
}
