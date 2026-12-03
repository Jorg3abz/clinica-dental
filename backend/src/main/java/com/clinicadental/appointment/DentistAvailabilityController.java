package com.clinicadental.appointment;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
public class DentistAvailabilityController {
    public record BlockRequest(@NotNull UUID dentistId,@NotNull java.time.LocalDateTime startsAt,@NotNull java.time.LocalDateTime endsAt,String reason){}
    private final DentistAvailabilityService availability;
    public DentistAvailabilityController(DentistAvailabilityService availability){this.availability=availability;}

    @GetMapping("/api/public/odontologos/{id}/disponibilidad")
    public DentistAvailabilityService.SlotResponse slots(@PathVariable UUID id,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fecha){return availability.availableSlots(id,fecha);}

    @GetMapping("/api/admin/bloqueos") public List<DentistAvailabilityService.BlockResponse> blocks(){return availability.blocks();}
    @PostMapping("/api/admin/bloqueos") @ResponseStatus(HttpStatus.CREATED)
    public DentistAvailabilityService.BlockResponse create(@Valid @RequestBody BlockRequest request){return availability.createBlock(new DentistAvailabilityService.BlockRequest(request.dentistId(),request.startsAt(),request.endsAt(),request.reason()));}
    @DeleteMapping("/api/admin/bloqueos/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable UUID id){availability.deleteBlock(id);}
}
