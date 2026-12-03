package com.clinicadental.history;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClinicalRecordRepository extends JpaRepository<ClinicalRecord,UUID> {
    @Query("select r from ClinicalRecord r join fetch r.appointment a join fetch a.service join fetch a.dentist where lower(a.patient.email)=lower(:email) order by a.startsAt desc")
    List<ClinicalRecord> findPatientRecords(@Param("email") String email);
    @Query("select coalesce(sum(r.amount),0) from ClinicalRecord r join r.appointment a where a.status=:status and a.startsAt between :from and :to")
    java.math.BigDecimal sumCompletedAmount(@Param("status") com.clinicadental.appointment.Appointment.Status status,@Param("from") LocalDateTime from,@Param("to") LocalDateTime to);
    boolean existsByAppointmentId(UUID appointmentId);
}
