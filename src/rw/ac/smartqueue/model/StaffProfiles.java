package rw.ac.smartqueue.model;

import java.io.Serializable;
import java.util.Date;


public class StaffProfiles implements Serializable {

    private static final long serialVersionUID = 1L;

 
    private int id;
    private String firstName;
    private String lastName;
    private String phone;
    private Date hireDate;

    private Branches branch;

    public StaffProfiles() {
    }

    public StaffProfiles(int id, String firstName, String lastName, String phone, Date hireDate, Branches branch) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.hireDate = hireDate;
        this.branch = branch;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Date getHireDate() {
        return hireDate;
    }

    public void setHireDate(Date hireDate) {
        this.hireDate = hireDate;
    }

    public Branches getBranch() {
        return branch;
    }

    public void setBranch(Branches branch) {
        this.branch = branch;
    }
    
    

  
}