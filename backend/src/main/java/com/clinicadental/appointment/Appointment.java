package com.clinicadental.appointment;

import com.clinicadental.auth.Patient;
import com.clinicadental.catalog.DentalService;
import com.clinicadental.catalog.Dentist;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name="appointments", indexes={@Index(columnList="startsAt"), @Index(columnList="patient_id")})
public class Appointment {
    public enum Status { PENDIENTE, CONFIRMADA, COMPLETADA, CANCELADA }
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) private Patient patient;
    @ManyToOne(optional=false) private DentalService service;
    @ManyToOne(optional=false) private Dentist dentist;
    @Column(nullable=false) private LocalDateTime startsAt;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private Status status=Status.PENDIENTE;
    @Column(length=500) private String notes;
    @Column(nullable=false) private boolean reminderSent=false;
    @Column(nullable=false, updatable=false) private Instant createdAt=Instant.now();
    protected Appointment() {}
    public Appointment(Patient patient, DentalService service, Dentist dentist, LocalDateTime startsAt) { this.patient=patient; this.service=service; this.dentist=dentist; this.startsAt=startsAt; }
    public UUID getId(){return id;} public Patient getPatient(){return patient;} public DentalService getService(){return service;}
    public Dentist getDentist(){return dentist;} public LocalDateTime getStartsAt(){return startsAt;} public Status getStatus(){return status;}
    public String getNotes(){return notes;} public Instant getCreatedAt(){return createdAt;}
    public boolean isReminderSent(){return reminderSent;} public void markReminderSent(){this.reminderSent=true;}
    public void reschedule(LocalDateTime date) { this.startsAt=date; this.status=Status.PENDIENTE; }
    public void changeStatus(Status status) { this.status=status; }
    public void setNotes(String notes) { this.notes=notes; }
}
