package model;

public class Equipment {

    private String equipmentId;
    private String name;
    private String type;

    public Equipment(String equipmentId, String name, String type) {
        this.equipmentId = equipmentId;
        this.name = name;
        this.type = type;
    }

    public String getEquipmentId() {
        return equipmentId;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public boolean matches(String equipmentName) {
        return name.equalsIgnoreCase(equipmentName);
    }
}