package com.clinicadental.catalog;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin")
public class AdminCatalogController {
    public record ServiceRequest(@NotBlank @Size(max=120) String name,@NotBlank @Size(max=1000) String description,@NotNull @DecimalMin("0") BigDecimal approximatePrice){}
    public record DentistRequest(@NotBlank @Size(max=200) String fullName,@NotBlank @Size(max=120) String specialty,@NotBlank @Size(max=1000) String experience,@NotBlank @Size(max=500) String schedule,@NotEmpty Set<DayOfWeek> workingDays,@NotNull LocalTime startTime,@NotNull LocalTime endTime){}
    public record ServiceResponse(UUID id,String name,String description,BigDecimal approximatePrice,boolean active){static ServiceResponse from(DentalService s){return new ServiceResponse(s.getId(),s.getName(),s.getDescription(),s.getApproximatePrice(),s.isActive());}}
    public record DentistResponse(UUID id,String fullName,String specialty,String experience,String schedule,Set<DayOfWeek> workingDays,LocalTime startTime,LocalTime endTime,boolean active,String photoUrl){static DentistResponse from(Dentist d){return new DentistResponse(d.getId(),d.getFullName(),d.getSpecialty(),d.getExperience(),d.getSchedule(),d.getWorkingDays(),d.getStartTime(),d.getEndTime(),d.isActive(),d.getPhotoFileName()==null?null:"/api/public/odontologos/"+d.getId()+"/foto");}}
    private final DentalServiceRepository services; private final DentistRepository dentists; private final DentistPhotoService photos;
    public AdminCatalogController(DentalServiceRepository services,DentistRepository dentists,DentistPhotoService photos){this.services=services;this.dentists=dentists;this.photos=photos;}
    @GetMapping("/servicios") public List<ServiceResponse> allServices(){return services.findAll().stream().map(ServiceResponse::from).toList();}
    @PostMapping("/servicios") @ResponseStatus(HttpStatus.CREATED) public ServiceResponse createService(@Valid @RequestBody ServiceRequest req){
        if(services.existsByNameIgnoreCase(req.name()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Ya existe un servicio con ese nombre.");
        return ServiceResponse.from(services.save(new DentalService(req.name().trim(),req.description().trim(),req.approximatePrice())));
    }
    @PutMapping("/servicios/{id}") public ServiceResponse updateService(@PathVariable UUID id,@Valid @RequestBody ServiceRequest req){var s=services.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));s.update(req.name().trim(),req.description().trim(),req.approximatePrice());return ServiceResponse.from(services.save(s));}
    @DeleteMapping("/servicios/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void archiveService(@PathVariable UUID id){var s=services.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));s.setActive(false);services.save(s);}
    @GetMapping("/odontologos") public List<DentistResponse> allDentists(){return dentists.findAll().stream().map(DentistResponse::from).toList();}
    @PostMapping("/odontologos") @ResponseStatus(HttpStatus.CREATED) public DentistResponse createDentist(@Valid @RequestBody DentistRequest req){validateSchedule(req);return DentistResponse.from(dentists.save(new Dentist(req.fullName().trim(),req.specialty().trim(),req.experience().trim(),req.schedule().trim(),req.workingDays(),req.startTime(),req.endTime())));}
    @PutMapping("/odontologos/{id}") public DentistResponse updateDentist(@PathVariable UUID id,@Valid @RequestBody DentistRequest req){validateSchedule(req);var d=dentists.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));d.update(req.fullName().trim(),req.specialty().trim(),req.experience().trim(),req.schedule().trim(),req.workingDays(),req.startTime(),req.endTime());return DentistResponse.from(dentists.save(d));}
    @PostMapping(value="/odontologos/{id}/foto",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public DentistResponse uploadDentistPhoto(@PathVariable UUID id,@RequestPart("foto") MultipartFile file){var d=dentists.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));String previous=d.getPhotoFileName();d.setPhotoFileName(photos.store(id,file));var saved=dentists.save(d);if(previous!=null&&!previous.equals(saved.getPhotoFileName()))photos.delete(previous);return DentistResponse.from(saved);}
    @DeleteMapping("/odontologos/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void archiveDentist(@PathVariable UUID id){var d=dentists.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));d.setActive(false);dentists.save(d);}
    private static void validateSchedule(DentistRequest request){if(!request.endTime().isAfter(request.startTime()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"La hora de cierre debe ser posterior a la de apertura.");}
}
