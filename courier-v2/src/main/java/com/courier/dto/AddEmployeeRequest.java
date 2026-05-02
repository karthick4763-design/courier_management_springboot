package com.courier.dto;

public class AddEmployeeRequest {
    private String name;
    private String address;
    private long   phone;
    private int    pincode;
    private String username;
    private String password;

    public AddEmployeeRequest() {}

    public String getName()     { return name; }
    public String getAddress()  { return address; }
    public long   getPhone()    { return phone; }
    public int    getPincode()  { return pincode; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }

    public void setName(String name)         { this.name = name; }
    public void setAddress(String address)   { this.address = address; }
    public void setPhone(long phone)         { this.phone = phone; }
    public void setPincode(int pincode)      { this.pincode = pincode; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
}
