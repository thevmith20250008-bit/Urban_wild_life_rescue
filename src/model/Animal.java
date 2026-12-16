package model;

public abstract class Animal {
    private String species;
    private String description;

    public Animal(String species, String description){
        this.species = species;
        this.description = description;
    }

    public String getSpecies() {
        return species;
    }

    public String getDescription() {
        return description;
    }

    public abstract String getCategory();
    public abstract int getRiskFactor();
    public abstract String getRequiredSkill();
}
