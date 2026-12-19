package rw.ac.smartqueue.model;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

public class Branches implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String address;
    private String city;
    private String phone;

    
    private Set<Counters> counters = new HashSet<Counters>();

    public Branches() {
    }

    public Branches(int id, String name, String address, String city, String phone) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.city = city;
        this.phone = phone;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Set<Counters> getCounters() {
        return counters;
    }

    public void setCounters(Set<Counters> counters) {
        this.counters = counters;
    }

   
}