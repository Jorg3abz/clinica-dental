package com.clinicadental.appointment;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
public class AppointmentController {
    private final AppointmentService service;
    public AppointmentController(AppointmentService service){this.service=service;}
    @PostMapping("/api/paciente/citas") @ResponseStatus(HttpStatus.CREATED)
    public AppointmentDtos.Response create(Authentication auth,@Valid @RequestBody AppointmentDtos.CreateRequest request){return service.create(auth.getName(),request);}
    @GetMapping("/api/paciente/citas") public List<AppointmentDtos.Response> own(Authentication auth){return service.own(auth.getName());}
    @PutMapping("/api/paciente/citas/{id}/reprogramar") public AppointmentDtos.Response reschedule(Authentication auth,@PathVariable UUID id,@Valid @RequestBody AppointmentDtos.RescheduleRequest request){return service.reschedule(auth.getName(),id,request.startsAt(),false);}
    @PostMapping("/api/paciente/citas/{id}/cancelar") public AppointmentDtos.Response cancel(Authentication auth,@PathVariable UUID id){return service.cancel(auth.getName(),id,false);}
    @GetMapping("/api/admin/citas") public List<AppointmentDtos.Response> all(){return service.all();}
    @PutMapping("/api/admin/citas/{id}/estado") public AppointmentDtos.Response status(@PathVariable UUID id,@Valid @RequestBody AppointmentDtos.StatusRequest request){return service.changeStatus(id,request.status());}
    @PutMapping("/api/admin/citas/{id}/reprogramar") public AppointmentDtos.Response adminReschedule(@PathVariable UUID id,@Valid @RequestBody AppointmentDtos.RescheduleRequest request){return service.reschedule("",id,request.startsAt(),true);}
    @PostMapping("/api/admin/citas/{id}/cancelar") public AppointmentDtos.Response adminCancel(@PathVariable UUID id){return service.cancel("",id,true);}
}
