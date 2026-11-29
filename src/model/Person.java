package model;

public abstract class Person {

    private String name;
    private String contactNumber;
    private String email;

    public Person(String name, String contactNumber, String email){
        this.name = name;
        this.contactNumber = contactNumber;
        this.email = email;
    }

    public String getName(){
        return name;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getEmail() {
        return email;
    }
    public abstract String getRole();
}
