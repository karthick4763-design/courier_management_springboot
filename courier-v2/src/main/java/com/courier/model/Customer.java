package com.courier.model;

import jakarta.persistence.*;

/**
 * Customer entity (original: courier.model.Customer extends Person).
 *
 * ID sequence starts at 101 to match the original:
 *   private static int idCounter = 100;  →  this.customerID = ++idCounter;  → first ID = 101
 */
@Entity
@Table(name = "customers")
public class Customer extends Person {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "customer_seq")
    @SequenceGenerator(
        name            = "customer_seq",
        sequenceName    = "customer_sequence",
        initialValue    = 101,
        allocationSize  = 1
    )
    private int customerID;

    @Column(unique = true, nullable = false)
    private String username;

    public Customer() {}

    /**
     * Normal constructor — auto-assigns next ID via JPA sequence.
     * (Original: new Customer(name, addr, phone, username))
     */
    public Customer(String name, String address, long phone, String username) {
        super(name, address, phone);
        this.username = username;
    }

    public int    getCustomerID() { return customerID; }
    public String getUsername()   { return username; }

    public void setUsername(String username) { this.username = username; }
}
