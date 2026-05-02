package com.courier.model;

import jakarta.persistence.MappedSuperclass;

/**
 * Base class (original: courier.model.Person).
 * MappedSuperclass — not an entity itself; its fields are inherited by Employee and Customer entities.
 */
@MappedSuperclass
public abstract class Person {

    protected String name;
    protected String address;
    protected long phone;

    public Person() {}

    public Person(String name, String address, long phone) {
        this.name    = name;
        this.address = address;
        this.phone   = phone;
    }

    public String getName()    { return name; }
    public String getAddress() { return address; }
    public long   getPhone()   { return phone; }

    public void setName(String name)       { this.name = name; }
    public void setAddress(String address) { this.address = address; }
    public void setPhone(long phone)       { this.phone = phone; }
}
