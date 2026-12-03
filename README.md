# Clínica Dental

Plataforma de clínica dental desarrollada con Spring Boot, MySQL y Angular.

## Avances por sprint

### Sprint 1 — implementado
- HU-0001: registro de pacientes.
- HU-0002: autenticación con correo y contraseña.
- HU-0003: recuperación con token de un solo uso y correo de reinicio.
- HU-0004: catálogo público de servicios y precios aproximados.
- HU-0005: perfiles públicos de odontólogos con especialidad, experiencia y horarios.

### Sprint 2 — implementado
- HU-0006: dirección, contacto y horarios configurables.
- HU-0007: alta, edición y archivo de servicios desde administración.
- HU-0008: solicitud de cita con servicio, odontólogo, fecha y hora, con verificación de conflictos.
- HU-0009: correo de solicitud y recordatorio un día antes de citas confirmadas. Mailpit recibe el correo local.
- HU-0010: cancelación y reprogramación con más de 24 horas de anticipación.
- HU-0011: consulta del estado de citas del paciente.
- HU-0012: historial clínico privado por paciente.

### Sprint 3 — implementado
- HU-0013: descarga de recetas médicas en PDF.
- HU-0014: actualización de datos del paciente.
- HU-0015: confirmar, reprogramar y cancelar citas desde administración.
- HU-0016: alta, edición y archivo de odontólogos y horarios.
- HU-0017: registro de diagnósticos, tratamientos, observaciones y fórmulas.
- HU-0018: activación o desactivación de pacientes; el backend comprueba el estado en cada solicitud autenticada.
- HU-0019: reporte por fechas de citas y valores registrados en historias clínicas.

El archivo de historias se usó como especificación funcional. Los actores del sistema son visitante (acceso público), paciente y administrador.

Las skills propias de este proyecto están aisladas en [.agents/skills](.agents/skills/README.md); no se instalan en el entorno global del usuario ni dentro de las dependencias de la aplicación.

## Requisitos
- Java 17 o superior y Maven 3.9+
- Node.js 20.19+ y npm
- Docker Desktop (para MySQL local) o MySQL 8+

## Inicio local
1. Copiar `.env.example` a `.env` y cambiar las credenciales antes de usar datos reales.
2. Cambiar todos los valores `REPLACE_...` de `.env`, definir `ADMIN_EMAIL` y una `ADMIN_PASSWORD` privada de al menos 12 caracteres, y ejecutar `docker compose up -d mysql mailpit`.
3. Iniciar el backend desde `backend` con `mvn spring-boot:run`; carga las variables de `../.env`.
4. Iniciar Angular desde `frontend` con `npm install` y `npm start`.
5. Abrir `http://localhost:4200`.

El backend escucha en `http://localhost:8080`; Swagger UI queda en `/swagger-ui.html`. Mailpit recibe el correo de desarrollo en `http://localhost:8025`. La recuperación genera un token de un solo uso con caducidad y no revela si el correo está registrado. Para SMTP real, configura las variables `MAIL_*` y `MAIL_AUTH`/`MAIL_STARTTLS` en `.env`. El catálogo y los reportes usan soles peruanos (PEN); las citas siguen la zona `America/Lima` (UTC-5).

## Configuración
Las variables están documentadas línea por línea en `.env.example`. El esquema se crea automáticamente (`ddl-auto=update`); antes de un despliegue con datos persistentes, cambia a migraciones versionadas. Las citas disponibles se calculan con los días y horas laborales de cada odontólogo, las citas existentes y los bloqueos de agenda definidos por administración.
