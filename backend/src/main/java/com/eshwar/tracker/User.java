package com.eshwar.tracker;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity @Table(name = "users")
public class User {
    public enum Role { EMPLOYEE, MANAGER, ADMIN }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @Column(unique = true, nullable = false) public String username;
    @JsonIgnore public String passwordHash;
    @Enumerated(EnumType.STRING) public Role role;
}
