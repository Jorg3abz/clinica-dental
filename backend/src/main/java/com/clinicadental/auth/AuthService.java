package com.clinicadental.auth;

import com.clinicadental.security.JwtService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final PatientRepository patients;
    private final PasswordResetTokenRepository resetTokens;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final ObjectProvider<JavaMailSender> mailSender;
    private final String frontendUrl;
    private final String mailFrom;
    private final boolean mailConfigured;
    private final SecureRandom random = new SecureRandom();

    public AuthService(PatientRepository patients, PasswordResetTokenRepository resetTokens, PasswordEncoder encoder,
        JwtService jwt, ObjectProvider<JavaMailSender> mailSender, @Value("${app.frontend-url}") String frontendUrl,
        @Value("${app.mail-from}") String mailFrom, @Value("${spring.mail.host:}") String mailHost) {
        this.patients=patients; this.resetTokens=resetTokens; this.encoder=encoder; this.jwt=jwt;
        this.mailSender=mailSender; this.frontendUrl=frontendUrl; this.mailFrom=mailFrom; this.mailConfigured=!mailHost.isBlank();
    }

    @Transactional
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        if (patients.existsByEmailIgnoreCase(request.email())) throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo.");
        Patient patient = patients.save(new Patient(request.firstName().trim(), request.lastName().trim(), request.email().trim().toLowerCase(), encoder.encode(request.password())));
        return response(patient);
    }

    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        Patient patient = patients.findByEmailIgnoreCase(request.email().trim()).filter(Patient::isActive)
            .filter(p -> encoder.matches(request.password(), p.getPasswordHash()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos."));
        return response(patient);
    }

    @Transactional
    public void requestPasswordReset(AuthDtos.ForgotRequest request) {
        patients.findByEmailIgnoreCase(request.email().trim()).filter(Patient::isActive).ifPresent(patient -> {
            byte[] bytes = new byte[32]; random.nextBytes(bytes);
            String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            resetTokens.save(new PasswordResetToken(patient, hash(token), Instant.now().plusSeconds(1800)));
            String link = frontendUrl + "/restablecer-contrasena?token=" + token;
            if (mailConfigured) {
                SimpleMailMessage message = new SimpleMailMessage(); message.setFrom(mailFrom);
                message.setTo(patient.getEmail()); message.setSubject("Recuperación de contraseña | Clínica Dental");
                message.setText("Usa este enlace antes de 30 minutos para cambiar tu contraseña: " + link);
                mailSender.ifAvailable(sender -> { try { sender.send(message); } catch (MailException ignored) { /* Keep the response identical whether or not the address exists. */ } });
            } else {
                // Email is disabled: keep the token private and avoid account-enumeration side channels.
            }
        });
    }

    @Transactional
    public void resetPassword(AuthDtos.ResetRequest request) {
        PasswordResetToken reset = resetTokens.findByTokenHash(hash(request.token()))
            .filter(t -> t.getUsedAt() == null && t.getExpiresAt().isAfter(Instant.now()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El enlace no es válido o venció."));
        Patient patient = reset.getPatient();
        // Password hash is updated through a repository-level modifying operation to keep the entity API small.
        patients.updatePasswordHash(patient.getId(), encoder.encode(request.newPassword()));
        reset.markUsed();
    }

    private AuthDtos.AuthResponse response(Patient p) {
        return new AuthDtos.AuthResponse(jwt.issue(p.getEmail(), p.getRole()),
            new AuthDtos.UserResponse(p.getId().toString(), p.getFirstName(), p.getLastName(), p.getEmail(), p.getRole()));
    }
    private static String hash(String token) {
        try { return java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8))); }
        catch (Exception e) { throw new IllegalStateException(e); }
    }
}
