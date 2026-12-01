package model;

public class TeamMember {

    private String memberId;
    private String name;
    private String speciality;

    public TeamMember(String memberId, String name, String speciality) {
        this.memberId = memberId;
        this.name = name;
        this.speciality = speciality;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public String getSpeciality() {
        return speciality;
    }
}