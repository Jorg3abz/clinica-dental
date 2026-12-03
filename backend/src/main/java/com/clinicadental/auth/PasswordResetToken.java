package com.clinicadental.auth;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "password_reset_tokens", indexes = @Index(columnList = "tokenHash", unique = true))
public class PasswordResetToken {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) private Patient patient;
    @Column(nullable = false, unique = true, length = 64) private String tokenHash;
    @Column(nullable = false) private Instant expiresAt;
    private Instant usedAt;
    protected PasswordResetToken() {}
    public PasswordResetToken(Patient patient, String tokenHash, Instant expiresAt) { this.patient = patient; this.tokenHash = tokenHash; this.expiresAt = expiresAt; }
    public Patient getPatient() { return patient; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getUsedAt() { return usedAt; }
    public void markUsed() { this.usedAt = Instant.now(); }
}
