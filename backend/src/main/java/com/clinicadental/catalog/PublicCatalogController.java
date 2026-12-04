package com.clinicadental.catalog;

import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public")
public class PublicCatalogController {
    private final DentalServiceRepository services;
    private final DentistRepository dentists;
    private final DentistPhotoService photos;
    public PublicCatalogController(DentalServiceRepository services, DentistRepository dentists,DentistPhotoService photos) { this.services=services; this.dentists=dentists;this.photos=photos; }
    @GetMapping("/servicios") public List<AdminCatalogController.ServiceResponse> services() { return services.findAllByActiveTrueOrderByNameAsc().stream().map(AdminCatalogController.ServiceResponse::from).toList(); }
    @GetMapping("/odontologos") public List<AdminCatalogController.DentistResponse> dentists() { return dentists.findAllByActiveTrueOrderByFullNameAsc().stream().map(AdminCatalogController.DentistResponse::from).toList(); }
    @GetMapping("/odontologos/{id}/foto") public ResponseEntity<byte[]> photo(@PathVariable UUID id){var d=dentists.findById(id).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));var image=photos.read(d.getPhotoFileName());return ResponseEntity.ok().header(HttpHeaders.CACHE_CONTROL,"public, max-age=86400").header(HttpHeaders.CONTENT_TYPE,image.contentType()).body(image.content());}
}
