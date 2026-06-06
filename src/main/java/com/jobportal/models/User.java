package com.jobportal.models;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data // LOMBOK: Invisibly creates getters, setters, and toString() for you
@NoArgsConstructor // LOMBOK: Invisibly creates an empty constructor
@AllArgsConstructor // LOMBOK: Invisibly creates a constructor with all fields
@Entity // HIBERNATE: Tells Hibernate "Turn this class into a database table"
@Table(name = "users") // HIBERNATE: Names the table "users" in MySQL
public class User {
    
    @Id // Tells MySQL this is the Primary Key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Tells MySQL to Auto-Increment (1, 2, 3...)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(nullable = false)
    private String password;
    
    @Column(nullable = false)
    private String role; // We will use this to separate "CANDIDATE" and "RECRUITER"
}