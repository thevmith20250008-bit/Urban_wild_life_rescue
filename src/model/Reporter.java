package model;

public class Reporter extends Person {

    private String reporterType;

    public Reporter(String name,String contactNumber, String email,String reporterType){
        super(name, contactNumber ,email);
    }
    public String getReporterType(){
        return reporterType;
    }
    @Override
    public String getRole(){
        return "Reporter";
    }
}
