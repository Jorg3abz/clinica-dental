package com.clinicadental.appointment;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {
    List<Appointment> findAllByPatientEmailIgnoreCaseOrderByStartsAtDesc(String email);
    List<Appointment> findAllByOrderByStartsAtDesc();
    boolean existsByDentistIdAndStartsAtAndStatusNot(UUID dentistId, LocalDateTime startsAt, Appointment.Status status);
    List<Appointment> findAllByDentistIdAndStartsAtGreaterThanEqualAndStartsAtLessThanAndStatusNot(UUID dentistId,LocalDateTime from,LocalDateTime to,Appointment.Status status);
    long countByStatusAndStartsAtBetween(Appointment.Status status, LocalDateTime from, LocalDateTime to);
    @Query("select a from Appointment a join fetch a.patient join fetch a.service join fetch a.dentist where a.status=:status and a.reminderSent=false and a.startsAt between :from and :to")
    List<Appointment> findReminderCandidates(@Param("status") Appointment.Status status,@Param("from") LocalDateTime from,@Param("to") LocalDateTime to);
}
