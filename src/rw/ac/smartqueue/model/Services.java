package rw.ac.smartqueue.model;

import java.io.Serializable;


public class Services implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String code;

    private int avgServiceMinutes;

    public Services() {
    }

    public Services(int id, String name, String code, int avgServiceMinutes) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.avgServiceMinutes = avgServiceMinutes;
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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public int getAvgServiceMinutes() {
        return avgServiceMinutes;
    }

    public void setAvgServiceMinutes(int avgServiceMinutes) {
        this.avgServiceMinutes = avgServiceMinutes;
    }
    
    


}