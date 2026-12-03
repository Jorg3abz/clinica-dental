package com.clinicadental.catalog;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name="dental_services")
public class DentalService {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @Column(nullable=false, unique=true, length=120) private String name;
    @Column(nullable=false, length=1000) private String description;
    @Column(nullable=false, precision=12, scale=2) private BigDecimal approximatePrice;
    @Column(nullable=false) private boolean active=true;
    protected DentalService() {}
    public DentalService(String name, String description, BigDecimal approximatePrice) { this.name=name; this.description=description; this.approximatePrice=approximatePrice; }
    public UUID getId(){return id;} public String getName(){return name;} public String getDescription(){return description;}
    public BigDecimal getApproximatePrice(){return approximatePrice;} public boolean isActive(){return active;}
    public void update(String name, String description, BigDecimal price) { this.name=name; this.description=description; this.approximatePrice=price; }
    public void setActive(boolean active) { this.active=active; }
}
