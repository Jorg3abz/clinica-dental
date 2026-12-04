package com.clinicadental.catalog;

import jakarta.persistence.*;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name="dentists")
public class Dentist {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @Column(nullable=false, length=200) private String fullName;
    @Column(nullable=false, length=120) private String specialty;
    @Column(nullable=false, length=1000) private String experience;
    @Column(nullable=false, length=500) private String schedule;
    @ElementCollection(fetch=FetchType.EAGER)
    @CollectionTable(name="dentist_working_days", joinColumns=@JoinColumn(name="dentist_id"))
    @Enumerated(EnumType.STRING) @Column(name="day_of_week", nullable=false, length=12)
    private Set<DayOfWeek> workingDays = new HashSet<>();
    @Column(name="workday_start") private LocalTime startTime;
    @Column(name="workday_end") private LocalTime endTime;
    @Column(name="photo_file_name", length=60) private String photoFileName;
    @Column(nullable=false) private boolean active=true;
    protected Dentist() {}
    public Dentist(String fullName, String specialty, String experience, String schedule) { this(fullName,specialty,experience,schedule,Set.of(DayOfWeek.MONDAY,DayOfWeek.TUESDAY,DayOfWeek.WEDNESDAY,DayOfWeek.THURSDAY,DayOfWeek.FRIDAY),LocalTime.of(8,0),LocalTime.of(17,0)); }
    public Dentist(String fullName,String specialty,String experience,String schedule,Set<DayOfWeek> workingDays,LocalTime startTime,LocalTime endTime) { this.fullName=fullName;this.specialty=specialty;this.experience=experience;this.schedule=schedule;this.workingDays=new HashSet<>(workingDays);this.startTime=startTime;this.endTime=endTime; }
    public UUID getId(){return id;} public String getFullName(){return fullName;} public String getSpecialty(){return specialty;}
    public String getExperience(){return experience;} public String getSchedule(){return schedule;} public boolean isActive(){return active;} public String getPhotoFileName(){return photoFileName;} public void setPhotoFileName(String fileName){this.photoFileName=fileName;}
    public Set<DayOfWeek> getWorkingDays(){return Set.copyOf(workingDays);} public LocalTime getStartTime(){return startTime;} public LocalTime getEndTime(){return endTime;}
    public boolean hasAvailability(){return !workingDays.isEmpty()&&startTime!=null&&endTime!=null;}
    public void update(String fullName,String specialty,String experience,String schedule,Set<DayOfWeek> workingDays,LocalTime startTime,LocalTime endTime){this.fullName=fullName;this.specialty=specialty;this.experience=experience;this.schedule=schedule;this.workingDays=new HashSet<>(workingDays);this.startTime=startTime;this.endTime=endTime;}
    public void setActive(boolean active){this.active=active;}
}
