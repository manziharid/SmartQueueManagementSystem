package rw.ac.smartqueue.model;

import java.io.Serializable;
import java.util.Date;


public class Tickets implements Serializable {

    private static final long serialVersionUID = 1L;

    
    private int id;
    
    private String ticketNumber;
    
    private String customerName;
    
    private String customerPhone;
    
    
    private TicketStatus status = TicketStatus.WAITING;
   
    
    private Priority priority = Priority.NORMAL;
    
    private Date createdAt = new Date();
    
    private Date calledAt;
    
    private Date completedAt;

  
    private Branches branch;

    
    private Services service;

    private Counters counter;

    public Tickets() {
    }

    public Tickets(int id, String ticketNumber, String customerName, String customerPhone,
            TicketStatus status, Priority priority, Branches branch, Services service) {
        this.id = id;
        this.ticketNumber = ticketNumber;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.status = status;
        this.priority = priority;
        this.branch = branch;
        this.service = service;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTicketNumber() {
        return ticketNumber;
    }

    public void setTicketNumber(String ticketNumber) {
        this.ticketNumber = ticketNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getCalledAt() {
        return calledAt;
    }

    public void setCalledAt(Date calledAt) {
        this.calledAt = calledAt;
    }

    public Date getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Date completedAt) {
        this.completedAt = completedAt;
    }

    public Branches getBranch() {
        return branch;
    }

    public void setBranch(Branches branch) {
        this.branch = branch;
    }

    public Services getService() {
        return service;
    }

    public void setService(Services service) {
        this.service = service;
    }

    public Counters getCounter() {
        return counter;
    }

    public void setCounter(Counters counter) {
        this.counter = counter;
    }
    
    
    

}