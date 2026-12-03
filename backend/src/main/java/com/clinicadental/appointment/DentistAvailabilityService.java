package com.clinicadental.appointment;

import com.clinicadental.catalog.Dentist;
import com.clinicadental.catalog.DentistRepository;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DentistAvailabilityService {
    public record SlotResponse(UUID dentistId,LocalDate date,List<LocalTime> slots){}
    public record BlockRequest(UUID dentistId,LocalDateTime startsAt,LocalDateTime endsAt,String reason){}
    public record BlockResponse(UUID id,UUID dentistId,String dentistName,LocalDateTime startsAt,LocalDateTime endsAt,String reason){static BlockResponse from(DentistAvailabilityBlock block){return new BlockResponse(block.getId(),block.getDentist().getId(),block.getDentist().getFullName(),block.getStartsAt(),block.getEndsAt(),block.getReason());}}

    private static final int SLOT_MINUTES=30;
    private final DentistRepository dentists;
    private final AppointmentRepository appointments;
    private final DentistAvailabilityBlockRepository blocks;
    private final Clock clinicClock;

    public DentistAvailabilityService(DentistRepository dentists,AppointmentRepository appointments,DentistAvailabilityBlockRepository blocks,Clock clinicClock){this.dentists=dentists;this.appointments=appointments;this.blocks=blocks;this.clinicClock=clinicClock;}

    @Transactional(readOnly=true)
    public SlotResponse availableSlots(UUID dentistId,LocalDate date){
        Dentist dentist=dentists.findById(dentistId).filter(Dentist::isActive).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Odontólogo no disponible."));
        return new SlotResponse(dentistId,date,calculate(dentist,date));
    }

    @Transactional
    public BlockResponse createBlock(BlockRequest request){
        if(request.startsAt()==null||request.endsAt()==null||!request.endsAt().isAfter(request.startsAt())||!request.startsAt().isAfter(LocalDateTime.now(clinicClock)))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"El bloqueo debe tener un inicio futuro y una hora final posterior.");
        Dentist dentist=dentists.findById(request.dentistId()).filter(Dentist::isActive).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Odontólogo no disponible."));
        return BlockResponse.from(blocks.save(new DentistAvailabilityBlock(dentist,request.startsAt(),request.endsAt(),request.reason())));
    }

    @Transactional(readOnly=true)
    public List<BlockResponse> blocks(){return blocks.findAllByOrderByStartsAtAsc().stream().map(BlockResponse::from).toList();}

    @Transactional
    public void deleteBlock(UUID id){if(!blocks.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Bloqueo no encontrado.");blocks.deleteById(id);}

    private List<LocalTime> calculate(Dentist dentist,LocalDate date){
        Set<DayOfWeek> workingDays=dentist.getWorkingDays();
        LocalTime start=dentist.getStartTime(),end=dentist.getEndTime();
        if(date==null||!workingDays.contains(date.getDayOfWeek())||start==null||end==null||!end.isAfter(start))return List.of();
        LocalDateTime dayStart=date.atStartOfDay(),dayEnd=date.plusDays(1).atStartOfDay();
        Set<LocalDateTime> occupied=appointments.findAllByDentistIdAndStartsAtGreaterThanEqualAndStartsAtLessThanAndStatusNot(dentist.getId(),dayStart,dayEnd,Appointment.Status.CANCELADA)
            .stream().map(Appointment::getStartsAt).collect(Collectors.toSet());
        List<DentistAvailabilityBlock> dayBlocks=blocks.findOverlappingDay(dentist.getId(),dayStart,dayEnd);
        LocalDateTime now=LocalDateTime.now(clinicClock);
        java.util.ArrayList<LocalTime> result=new java.util.ArrayList<>();
        for(LocalTime slot=start;!slot.plusMinutes(SLOT_MINUTES).isAfter(end);slot=slot.plusMinutes(SLOT_MINUTES)){
            LocalDateTime slotStart=LocalDateTime.of(date,slot),slotEnd=slotStart.plusMinutes(SLOT_MINUTES);
            boolean blocked=dayBlocks.stream().anyMatch(block->slotStart.isBefore(block.getEndsAt())&&slotEnd.isAfter(block.getStartsAt()));
            if(slotStart.isAfter(now)&&!occupied.contains(slotStart)&&!blocked)result.add(slot);
        }
        return List.copyOf(result);
    }
}
