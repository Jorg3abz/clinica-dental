package com.clinicadental.auth;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "patients", uniqueConstraints = @UniqueConstraint(columnNames = "email"))
public class Patient {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(nullable = false, length = 100) private String firstName;
    @Column(nullable = false, length = 100) private String lastName;
    @Column(nullable = false, length = 190) private String email;
    @Column(nullable = false) private String passwordHash;
    @Column(length = 30) private String phone;
    @Column(nullable = false, length = 20) private String role = "PACIENTE";
    @Column(nullable = false) private boolean active = true;
    @Column(nullable = false, updatable = false) private Instant createdAt = Instant.now();

    protected Patient() {}
    public Patient(String firstName, String lastName, String email, String passwordHash) {
        this.firstName = firstName; this.lastName = lastName; this.email = email; this.passwordHash = passwordHash;
    }
    public UUID getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getPhone() { return phone; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
    public String getRole() { return role; }
    public void updateProfile(String firstName, String lastName, String phone) { this.firstName=firstName; this.lastName=lastName; this.phone=phone; }
    public void setActive(boolean active) { this.active=active; }
    public void setRole(String role) { this.role=role; }
}
