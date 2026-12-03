package com.clinicadental.auth;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;
    public AuthController(AuthService service) { this.service = service; }
    @PostMapping("/registro") @ResponseStatus(HttpStatus.CREATED)
    public AuthDtos.AuthResponse register(@Valid @RequestBody AuthDtos.RegisterRequest request) { return service.register(request); }
    @PostMapping("/iniciar-sesion") public AuthDtos.AuthResponse login(@Valid @RequestBody AuthDtos.LoginRequest request) { return service.login(request); }
    @PostMapping("/recuperar-contrasena") @ResponseStatus(HttpStatus.ACCEPTED)
    public java.util.Map<String,String> forgot(@Valid @RequestBody AuthDtos.ForgotRequest request) {
        service.requestPasswordReset(request); return java.util.Map.of("message", "Si el correo está registrado, recibirás instrucciones para recuperar tu cuenta.");
    }
    @PostMapping("/restablecer-contrasena") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reset(@Valid @RequestBody AuthDtos.ResetRequest request) { service.resetPassword(request); }
}
