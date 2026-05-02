package com.courier.dto;

public class RegisterCustomerRequest {
    private String username;
    private String password;
    private String name;
    private String address;
    private long   phone;

    public RegisterCustomerRequest() {}

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getName()     { return name; }
    public String getAddress()  { return address; }
    public long   getPhone()    { return phone; }

    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setName(String name)         { this.name = name; }
    public void setAddress(String address)   { this.address = address; }
    public void setPhone(long phone)         { this.phone = phone; }
}
