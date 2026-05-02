package com.courier.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "couriers")
public class Courier {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "courier_seq")
    @SequenceGenerator(
        name           = "courier_seq",
        sequenceName   = "courier_sequence",
        initialValue   = 5001,
        allocationSize = 1
    )
    private int trackingID;

    private String receiverName;
    private String destination;
    private double weight;
    private String status;
    private double cost;

    /** Auto-set on insert — used for daily Excel reports */
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id")
    private Customer sender;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "employee_id")
    private Employee assignedEmployee;

    public Courier() {}

    public Courier(Customer sender, String receiverName,
                   String destination, double weight, Employee emp) {
        this.sender           = sender;
        this.receiverName     = receiverName;
        this.destination      = destination;
        this.weight           = weight;
        this.assignedEmployee = emp;
        this.status           = "Booked";
        calculateCost();
    }

    private void calculateCost() { this.cost = weight * 50; }

    public int           getTrackingID()       { return trackingID; }
    public String        getReceiverName()     { return receiverName; }
    public String        getDestination()      { return destination; }
    public double        getWeight()           { return weight; }
    public String        getStatus()           { return status; }
    public double        getCost()             { return cost; }
    public Customer      getSender()           { return sender; }
    public Employee      getAssignedEmployee() { return assignedEmployee; }
    public LocalDateTime getCreatedAt()        { return createdAt; }

    @com.fasterxml.jackson.annotation.JsonIgnore
    public Employee getEmployee() { return assignedEmployee; }

    public String getSenderUsername()   { return sender != null ? sender.getUsername() : ""; }
    public String getEmployeeUsername() { return assignedEmployee != null ? assignedEmployee.getUsername() : ""; }

    public void updateStatus(String status) { this.status = status; }
    public String getDetails() {
        return trackingID + " | To: " + destination + " | Status: " + status + " | Cost: Rs." + cost;
    }

    public void setStatus(String status)        { this.status = status; }
    public void setSender(Customer sender)      { this.sender = sender; }
    public void setAssignedEmployee(Employee e) { this.assignedEmployee = e; }
}
