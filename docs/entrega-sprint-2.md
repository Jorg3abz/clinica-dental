# Entrega ágil — Sprint 2

## Alcance de esta entrega

El proyecto completo tiene tres sprints, pero este documento presenta únicamente el Sprint 2. La consigna solicita cinco historias; por eso se seleccionan HU-0006 a HU-0010, las primeras cinco de ese sprint en el backlog fuente. HU-0011 y HU-0012 siguen en el backlog original del proyecto y quedan fuera de esta entrega.

Las estimaciones son puntos de historia propuestos para explicar el esfuerzo relativo. Deben validarse con el equipo si se cuenta con su acuerdo y velocidad real.

## Sprint Goal

**Permitir que pacientes y visitantes conozcan la clínica, y que los pacientes puedan solicitar y gestionar sus citas con comunicaciones oportunas.**

## Historias de usuario seleccionadas

### HU-0006 — Información de la clínica

- **Historia:** Como visitante, quiero consultar la ubicación, los horarios y los datos de contacto de la clínica para saber cómo comunicarme o acudir.
- **Criterios de aceptación:**
  1. La página pública muestra dirección, teléfono, correo y horario de atención.
  2. La información se obtiene de la configuración de la clínica, sin datos personales o administrativos expuestos.
  3. Si la dirección o algún dato no está configurado, la página muestra un texto alternativo legible.
  4. La información se puede consultar sin iniciar sesión.
- **Estimación:** 2 puntos.
- **Estado:** Completa.
- **Aporte al Sprint Goal:** Hace visible al visitante cómo encontrar y contactar la clínica.

### HU-0007 — Gestión del catálogo de servicios

- **Historia:** Como administrador, quiero agregar, editar y archivar servicios dentales para mantener vigente la oferta de la clínica.
- **Criterios de aceptación:**
  1. El administrador puede crear un servicio con nombre, descripción y precio válido.
  2. El administrador puede modificar los datos de un servicio existente.
  3. Al archivar un servicio, este deja de aparecer en el catálogo público y en nuevas solicitudes.
  4. Los formularios muestran errores cuando faltan datos requeridos o el precio es inválido.
  5. Las operaciones administrativas requieren una sesión con rol administrador.
- **Estimación:** 5 puntos.
- **Estado:** Completa.
- **Aporte al Sprint Goal:** Mantiene confiable la lista de tratamientos que el paciente puede consultar y solicitar.

### HU-0008 — Solicitud de cita

- **Historia:** Como paciente, quiero solicitar una cita eligiendo servicio, odontólogo, fecha y hora disponible para recibir atención dental.
- **Criterios de aceptación:**
  1. Solo una persona autenticada como paciente puede enviar una solicitud.
  2. El formulario requiere servicio, odontólogo, fecha y hora.
  3. El sistema guarda la fecha y hora seleccionadas con la solicitud.
  4. Si el horario ya está ocupado o no está disponible, el sistema rechaza la solicitud y explica el motivo.
  5. Una solicitud válida queda registrada con estado **Pendiente** para revisión de la clínica.
- **Estimación:** 8 puntos.
- **Estado:** Completa.
- **Aporte al Sprint Goal:** Convierte la consulta pública de servicios y profesionales en una solicitud de atención concreta.

### HU-0009 — Comunicación de la cita

- **Historia:** Como paciente, quiero recibir por correo la información y los avisos de mi cita para recordar cuándo debo asistir.
- **Criterios de aceptación:**
  1. El correo de solicitud identifica el servicio, el odontólogo y la fecha y hora solicitadas.
  2. Cuando la clínica confirma una cita, el correo comunica su estado y horario confirmado.
  3. Las citas confirmadas reciben un recordatorio aproximadamente un día antes.
  4. Una cita pendiente o cancelada no genera el recordatorio de asistencia.
  5. En desarrollo local, los correos se pueden revisar en Mailpit.
- **Estimación:** 3 puntos.
- **Estado:** Completa.
- **Aporte al Sprint Goal:** Mantiene informado al paciente desde la solicitud hasta el recordatorio de su atención.

### HU-0010 — Cancelación y reprogramación

- **Historia:** Como paciente, quiero cancelar o reprogramar una cita con anticipación para acomodar cambios en mis planes.
- **Criterios de aceptación:**
  1. El paciente solo puede modificar sus propias citas abiertas.
  2. La solicitud de cancelación o reprogramación se permite con más de 24 horas de anticipación.
  3. Una reprogramación requiere una nueva fecha y hora disponible.
  4. Al reprogramar, el horario cambia y la cita vuelve a estado **Pendiente** para revisión.
  5. Si no se cumplen las reglas, la cita permanece sin cambios y se informa el motivo.
- **Estimación:** 5 puntos.
- **Estado:** Completa.
- **Aporte al Sprint Goal:** Permite que el paciente gestione su agenda sin perder el control de las citas de la clínica.

**Estimación total seleccionada:** 23 puntos de historia.

## Incremento funcional del Sprint 2

El incremento reúne la ficha pública de la clínica, la administración del catálogo, la solicitud de citas, sus avisos por correo y las acciones de cancelación y reprogramación del paciente. La solicitud conserva su fecha y hora y queda pendiente hasta que la clínica la revise.

Como parte del incremento también se actualizó la paleta de colores y se rediseñó la interfaz para dar una presentación visual coherente a las vistas públicas, de paciente y de administración.

## Eventos Scrum y evidencia para la presentación

Para evidenciar colaboración real del equipo, acompañen esta entrega con sus propios registros. No se deben presentar como ocurridos eventos que no se realizaron.

- **Sprint Planning:** mostrar cómo el equipo seleccionó las cinco historias, acordó el objetivo y estimó los puntos.
- **Daily Scrum:** adjuntar una nota o captura real con avances, siguiente paso y bloqueos de cada integrante.
- **Sprint Review:** demostrar la página pública, la gestión del catálogo, la solicitud de cita y su estado; usar Mailpit para mostrar los correos locales.
- **Retrospectiva:** registrar una práctica que funcionó, un problema observado y una acción concreta para el siguiente sprint.

## Guion breve de demostración

1. Como visitante, abrir la información pública de la clínica.
2. Como administrador, crear o editar un servicio y comprobar que el catálogo público refleje el cambio.
3. Como paciente, solicitar una cita con fecha y hora disponibles y mostrar el estado Pendiente.
4. Intentar una hora ocupada y mostrar el mensaje de disponibilidad.
5. Mostrar la cancelación o reprogramación sujeta a la regla de 24 horas y revisar los correos locales en Mailpit.

## 2. Actualización del Product Backlog — Sprint 2

### Orden priorizado

El orden considera el valor para el paciente, las dependencias funcionales y la urgencia de disponer de un flujo de citas completo. Los puntos mantienen las estimaciones de la sección anterior.

| Orden | Ítem | Descripción breve | Prioridad | Puntos | Comentario de priorización |
|---:|---|---|---|---:|---|
| 1 | HU-0007 | Mantener servicios del catálogo desde administración | Alta | 5 | Se propone elevarla de Media a Alta porque la solicitud de citas depende de que los servicios estén disponibles y vigentes. |
| 2 | HU-0008 | Solicitar una cita con servicio, odontólogo, fecha y hora | Alta | 8 | Entrega el principal valor del flujo del paciente; requiere catálogo y profesionales ya disponibles. |
| 3 | HU-0010 | Cancelar o reprogramar una cita con anticipación | Alta | 5 | Completa el ciclo de gestión después de que existe una cita y reduce conflictos de agenda. |
| 4 | HU-0006 | Consultar ubicación y contacto de la clínica | Alta | 2 | Facilita que el visitante contacte o encuentre la clínica; es independiente del flujo de reserva y puede avanzar en paralelo. |
| 5 | HU-0009 | Recibir mensajes y recordatorios de la cita | Media | 3 | Aporta valor después de reservar, pero depende del flujo de citas y de sus estados; por eso se planifica tras el registro de citas. |

### Refinamientos y desglose

Estos refinamientos hacen verificable el alcance de las cinco historias para esta entrega:

- **HU-0006:** separar dirección, teléfono, correo y horario como datos configurables y visibles públicamente.
- **Interfaz del incremento:** actualizar la paleta de colores y reorganizar el diseño visual para mejorar la claridad y mantener consistencia entre las pantallas del Sprint 2.
- **HU-0007:** precisar “eliminar” como archivar/desactivar el servicio para conservar referencias de citas anteriores; validar nombre, descripción y precio.
- **HU-0008:** desglosar el flujo en selección de servicio y odontólogo, consulta de fecha/hora, validación de conflictos y registro de la solicitud como Pendiente.
- **HU-0009:** separar el correo de recepción de solicitud, el mensaje al confirmar y el recordatorio previo; en desarrollo local, revisar el envío en Mailpit.
- **HU-0010:** fijar la regla de más de 24 horas, validar que el paciente modifique solo sus propias citas y volver a estado Pendiente después de reprogramar.

### Candidatos para el siguiente sprint

Como corte de planificación al finalizar este Sprint 2, se proponen los elementos que no forman parte de las cinco historias seleccionadas:

1. **HU-0011 — Consultar estado de citas:** prioridad Alta, propuesta de 3 puntos. Depende de tener solicitudes de cita registradas y permite al paciente seguir su estado.
2. **HU-0012 — Consultar historial clínico:** prioridad Media, propuesta de 5 puntos. Requiere atenciones e información clínica registrada; debe conservar el acceso privado por paciente.

Estas son propuestas para el backlog futuro de esta entrega académica; no describen un resultado de un sprint posterior.

### Cambio de prioridad y justificación

Se propone un único cambio de prioridad para el ejercicio: **HU-0007 pasa de Media a Alta**. La dependencia del catálogo con el flujo de reserva hace conveniente asegurar la gestión de los servicios antes de construir y demostrar la solicitud de citas. HU-0006, HU-0008 y HU-0010 conservan la prioridad Alta del backlog fuente; HU-0009 conserva Media porque necesita el flujo de cita y sus estados.

El archivo fuente no registra decisiones históricas de repriorización ni actas del equipo. Por eso, el cambio anterior se presenta como una propuesta de refinamiento del backlog, no como una decisión pasada del equipo.

## 4. Reflexión del Sprint 2 — Sprint Retrospective

Un reto técnico del Sprint 2 fue mantener coherentes la fecha y la hora elegidas por el paciente entre el formulario, la validación de disponibilidad y el registro de la cita. También fue necesario configurar el correo de desarrollo para poder revisar las notificaciones sin depender de un servidor SMTP externo. El incremento resuelve esos puntos validando conflictos en el backend y usando Mailpit para inspeccionar los correos locales.

### Acción concreta para el Sprint 3

Antes de la revisión del próximo incremento, realizar una prueba completa con una cuenta de paciente y otra de administrador: reservar una fecha y hora, confirmar la cita, verificar que ambas vistas conserven el mismo horario y revisar el correo generado en Mailpit. En la planificación, dividir cada historia en tareas de interfaz, API y persistencia, y revisar diariamente bloqueos de integración para resolverlos antes de la demostración.

## 5. Evaluación de la calidad del código

Se ejecutaron pruebas unitarias aisladas con JUnit 5 y Mockito, sin iniciar el contexto de Spring. La primera valida una capacidad base de Sprint 1 que Sprint 2 necesita para que un paciente pueda reservar; las otras dos cubren disponibilidad y registro de citas del Sprint 2.

| Caso | Precondición | Pasos | Resultado esperado | Resultado obtenido | Evidencia |
|---|---|---|---|---|---|
| T-01 — Disponibilidad de HU-0008 | Odontóloga activa trabaja lunes de 09:00 a 11:00; existe una cita a las 09:30 y un bloqueo de 10:00 a 10:30. | Consultar horarios del lunes y del domingo siguiente. | El lunes solo ofrece 09:00 y 10:30; el domingo no ofrece horarios. | **Aprobado:** devuelve esos dos horarios para el lunes y una lista vacía para el domingo. | [Prueba](../backend/src/test/java/com/clinicadental/appointment/DentistAvailabilityServiceTest.java) · [Reporte Surefire](../backend/target/surefire-reports/com.clinicadental.appointment.DentistAvailabilityServiceTest.txt) |
| T-02 — Solicitud de HU-0008 | Paciente, servicio y odontólogo activos; la API de disponibilidad devuelve libre la hora solicitada. | Enviar una solicitud de cita con esa fecha y hora. | Se persiste una cita con el mismo horario y estado Pendiente. | **Aprobado:** la cita se guarda y la respuesta conserva servicio, odontólogo, horario y estado Pendiente. | [Prueba](../backend/src/test/java/com/clinicadental/appointment/AppointmentServiceTest.java) · [Reporte Surefire](../backend/target/surefire-reports/com.clinicadental.appointment.AppointmentServiceTest.txt) |
| T-03 — Registro de paciente, requisito base para HU-0008 | El correo no está registrado y el encoder y JWT responden correctamente. | Registrar un paciente con espacios y mayúsculas en los datos de entrada. | Se normaliza nombre y correo, se guarda la contraseña codificada y se devuelve un token de paciente. | **Aprobado:** se verificaron correo normalizado, contraseña codificada, token y rol PACIENTE. | [Prueba](../backend/src/test/java/com/clinicadental/auth/AuthServiceTest.java) · [Reporte Surefire](../backend/target/surefire-reports/com.clinicadental.auth.AuthServiceTest.txt) |

**Ejecución:** desde la carpeta backend, ejecutar el comando Maven: mvn "-Dtest=AuthServiceTest,DentistAvailabilityServiceTest,AppointmentServiceTest" test. Resultado de Surefire: **3 pruebas ejecutadas, 0 fallidas, 0 errores y 0 omitidas**. Las pruebas no detectaron fallos, por lo que en esta ejecución no fue necesario corregir lógica de producción.

La evidencia presentada es automatizada (reportes de Maven); no se realizaron pruebas manuales de interfaz en esta ejecución, así que no se atribuyen capturas manuales.
