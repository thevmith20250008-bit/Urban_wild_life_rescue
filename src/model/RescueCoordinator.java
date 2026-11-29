package model;

public class RescueCoordinator extends Person{

    private String staffId;

    public RescueCoordinator(String name,String contactNumber,String email,String staffId){
        super(name, contactNumber, email);
        this.staffId = staffId;
    }
    public String getStaffId(){
        return staffId;
    }
    @Override
    public String getRole(){
        return "Rescue Coordinator";
    }
}
