package com.clinicadental.appointment;

import com.clinicadental.catalog.Dentist;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name="dentist_availability_blocks", indexes={@Index(columnList="dentist_id,starts_at,ends_at")})
public class DentistAvailabilityBlock {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) private Dentist dentist;
    @Column(name="starts_at",nullable=false) private LocalDateTime startsAt;
    @Column(name="ends_at",nullable=false) private LocalDateTime endsAt;
    @Column(length=300) private String reason;
    protected DentistAvailabilityBlock() {}
    public DentistAvailabilityBlock(Dentist dentist,LocalDateTime startsAt,LocalDateTime endsAt,String reason){this.dentist=dentist;this.startsAt=startsAt;this.endsAt=endsAt;this.reason=reason;}
    public UUID getId(){return id;} public Dentist getDentist(){return dentist;} public LocalDateTime getStartsAt(){return startsAt;} public LocalDateTime getEndsAt(){return endsAt;} public String getReason(){return reason;}
}
