package com.clinicadental.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class PatientController {
    public record ProfileRequest(@NotBlank @Size(max=100) String firstName,@NotBlank @Size(max=100) String lastName,@Size(max=30) String phone){}
    public record ProfileResponse(UUID id,String firstName,String lastName,String email,String phone,boolean active,String role){static ProfileResponse from(Patient p){return new ProfileResponse(p.getId(),p.getFirstName(),p.getLastName(),p.getEmail(),p.getPhone(),p.isActive(),p.getRole());}}
    private final PatientRepository patients;
    public PatientController(PatientRepository patients){this.patients=patients;}
    @GetMapping("/api/paciente/perfil") public ProfileResponse profile(Authentication auth){return patients.findByEmailIgnoreCase(auth.getName()).map(ProfileResponse::from).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
    @PutMapping("/api/paciente/perfil") public ProfileResponse update(Authentication auth,@Valid @RequestBody ProfileRequest req){var p=patients.findByEmailIgnoreCase(auth.getName()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));p.updateProfile(req.firstName().trim(),req.lastName().trim(),req.phone());return ProfileResponse.from(patients.save(p));}
    @GetMapping("/api/admin/usuarios") public List<ProfileResponse> users(){return patients.findAllByOrderByCreatedAtDesc().stream().map(ProfileResponse::from).toList();}
    @PutMapping("/api/admin/usuarios/{id}/activo") public ProfileResponse active(@PathVariable UUID id,@RequestParam boolean value){var p=patients.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));p.setActive(value);return ProfileResponse.from(patients.save(p));}
}
