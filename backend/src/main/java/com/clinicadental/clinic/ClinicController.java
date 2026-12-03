package com.clinicadental.clinic;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ClinicController {
    public record ClinicInfo(String name, String address, String phone, String email, String hours, String currency) {}
    private final ClinicInfo info;

    public ClinicController(
            @Value("${app.clinic.name}") String name,
            @Value("${app.clinic.address}") String address,
            @Value("${app.clinic.phone}") String phone,
            @Value("${app.clinic.email}") String email,
            @Value("${app.clinic.hours}") String hours,
            @Value("${app.clinic.currency}") String currency) {
        this.info = new ClinicInfo(name, address, phone, email, hours, currency);
    }

    @GetMapping("/api/clinica")
    public ClinicInfo info() { return info; }
}
