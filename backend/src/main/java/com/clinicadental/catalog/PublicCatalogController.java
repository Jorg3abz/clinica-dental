package com.clinicadental.catalog;

import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public")
public class PublicCatalogController {
    private final DentalServiceRepository services;
    private final DentistRepository dentists;
    public PublicCatalogController(DentalServiceRepository services, DentistRepository dentists) { this.services=services; this.dentists=dentists; }
    @GetMapping("/servicios") public List<AdminCatalogController.ServiceResponse> services() { return services.findAllByActiveTrueOrderByNameAsc().stream().map(AdminCatalogController.ServiceResponse::from).toList(); }
    @GetMapping("/odontologos") public List<AdminCatalogController.DentistResponse> dentists() { return dentists.findAllByActiveTrueOrderByFullNameAsc().stream().map(AdminCatalogController.DentistResponse::from).toList(); }
}
