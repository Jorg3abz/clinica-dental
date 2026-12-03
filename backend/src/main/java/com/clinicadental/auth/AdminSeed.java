package com.clinicadental.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminSeed {
    @Bean CommandLineRunner provisionAdministrator(PatientRepository patients,PasswordEncoder encoder,
            @Value("${app.admin.email:}") String email,@Value("${app.admin.password:}") String password) {
        return args -> {
            if(email.isBlank() || password.length()<12) return;
            patients.findByEmailIgnoreCase(email).ifPresentOrElse(existing -> {
                // Never promote an account that could have registered before the bootstrap ran.
            }, () -> {var admin=new Patient("Administrador","Clínica",email.trim().toLowerCase(),encoder.encode(password));admin.setRole("ADMINISTRADOR");patients.save(admin);});
        };
    }
}
