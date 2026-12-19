package rw.ac.smartqueue.model;

import java.io.Serializable;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;


public class UserAccounts implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String fullName;
    private String phone;
    private String username;
    private String passwordHash;
    private String email;
    private Role role;
    private boolean active = true;

    private StaffProfiles staffProfile;

    public UserAccounts() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public StaffProfiles getStaffProfile() {
        return staffProfile;
    }

    public void setStaffProfile(StaffProfiles staffProfile) {
        this.staffProfile = staffProfile;
    }

    public UserAccounts(int id, String fullName, String phone, String username, String passwordHash, String email, Role role, StaffProfiles staffProfile) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.role = role;
        this.staffProfile = staffProfile;
    }



}