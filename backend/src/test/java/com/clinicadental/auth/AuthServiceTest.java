package com.clinicadental.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.clinicadental.security.JwtService;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock PatientRepository patients;
    @Mock PasswordResetTokenRepository resetTokens;
    @Mock PasswordEncoder encoder;
    @Mock JwtService jwt;
    @Mock ObjectProvider<JavaMailSender> mailSender;

    private AuthService service;

    @BeforeEach
    void setUp() {
        service = new AuthService(patients, resetTokens, encoder, jwt, mailSender,
            "http://localhost:4200", "no-reply@clinica.example", "");
    }

    @Test
    void registerNormalizesEmailAndStoresEncodedPatientPassword() {
        UUID patientId = UUID.randomUUID();
        when(patients.existsByEmailIgnoreCase("  ANA@CORREO.PE ")).thenReturn(false);
        when(encoder.encode("Secreto123")).thenReturn("hash-seguro");
        when(patients.save(any(Patient.class))).thenAnswer(call -> {
            Patient patient = call.getArgument(0);
            ReflectionTestUtils.setField(patient, "id", patientId);
            return patient;
        });
        when(jwt.issue("ana@correo.pe", "PACIENTE")).thenReturn("token-de-prueba");

        AuthDtos.AuthResponse response = service.register(new AuthDtos.RegisterRequest(
            " Ana ", " Pérez ", "  ANA@CORREO.PE ", "Secreto123"));

        ArgumentCaptor<Patient> savedPatient = ArgumentCaptor.forClass(Patient.class);
        verify(patients).save(savedPatient.capture());
        assertEquals("ana@correo.pe", savedPatient.getValue().getEmail());
        assertEquals("Ana", savedPatient.getValue().getFirstName());
        assertEquals("hash-seguro", savedPatient.getValue().getPasswordHash());
        assertEquals("token-de-prueba", response.token());
        assertEquals("PACIENTE", response.user().role());
    }
}
