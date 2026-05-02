package com.courier.model;

import jakarta.persistence.*;

/**
 * Persistent user account (original: courier.model.UserAccount).
 * Roles: ADMIN / EMPLOYEE / CUSTOMER
 * Replaces the static ArrayList<UserAccount> in AuthSystem with a JPA entity stored in H2.
 */
@Entity
@Table(name = "user_accounts")
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String role;   // ADMIN / CUSTOMER / EMPLOYEE

    public UserAccount() {}

    public UserAccount(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role     = role;
    }

    public Long   getId()       { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole()     { return role; }

    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(String role)         { this.role = role; }
}
