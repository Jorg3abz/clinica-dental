package com.clinicadental.appointment;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DentistAvailabilityBlockRepository extends JpaRepository<DentistAvailabilityBlock,UUID> {
    @Query("select b from DentistAvailabilityBlock b where b.dentist.id=:dentistId and b.startsAt<:dayEnd and b.endsAt>:dayStart")
    List<DentistAvailabilityBlock> findOverlappingDay(@Param("dentistId") UUID dentistId,@Param("dayStart") LocalDateTime dayStart,@Param("dayEnd") LocalDateTime dayEnd);
    List<DentistAvailabilityBlock> findAllByOrderByStartsAtAsc();
}
