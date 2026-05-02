package com.courier.model;

import jakarta.persistence.*;

/**
 * Employee entity (original: courier.model.Employee extends Person).
 * Auto-generated empId replaces the manual employees.size() + 1 assignment.
 * Default availability is "ON_WORK", matching the original.
 */
@Entity
@Table(name = "employees")
public class Employee extends Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int empId;

    @Column(unique = true, nullable = false)
    private String username;

    private int pincode;

    private String availability = "ON_WORK";   // default, same as original

    public Employee() {}

    /**
     * Normal constructor used when admin adds a new employee.
     * (Original: new Employee(employees.size()+1, name, addr, phone, username, pin))
     */
    public Employee(String name, String address, long phone, String username, int pincode) {
        super(name, address, phone);
        this.username     = username;
        this.pincode      = pincode;
        this.availability = "ON_WORK";
    }

    public int    getEmpId()        { return empId; }
    public String getUsername()     { return username; }
    public int    getPincode()      { return pincode; }
    public String getAvailability() { return availability; }

    public void setAvailability(String status) { this.availability = status; }
    public void setUsername(String username)   { this.username = username; }
    public void setPincode(int pincode)        { this.pincode = pincode; }
}
