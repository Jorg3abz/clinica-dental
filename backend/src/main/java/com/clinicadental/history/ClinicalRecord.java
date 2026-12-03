package com.clinicadental.history;

import com.clinicadental.appointment.Appointment;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="clinical_records")
public class ClinicalRecord {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @OneToOne(optional=false,fetch=FetchType.LAZY) private Appointment appointment;
    @Column(nullable=false,length=2000) private String diagnosis;
    @Column(nullable=false,length=2000) private String treatment;
    @Column(length=2000) private String observations;
    @Column(length=3000) private String prescription;
    @Column(nullable=false,precision=12,scale=2) private BigDecimal amount;
    @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now();
    protected ClinicalRecord(){}
    public ClinicalRecord(Appointment a,String diagnosis,String treatment,String observations,String prescription,BigDecimal amount){this.appointment=a;this.diagnosis=diagnosis;this.treatment=treatment;this.observations=observations;this.prescription=prescription;this.amount=amount;}
    public UUID getId(){return id;} public Appointment getAppointment(){return appointment;} public String getDiagnosis(){return diagnosis;}
    public String getTreatment(){return treatment;} public String getObservations(){return observations;} public String getPrescription(){return prescription;}
    public BigDecimal getAmount(){return amount;} public Instant getCreatedAt(){return createdAt;}
}
