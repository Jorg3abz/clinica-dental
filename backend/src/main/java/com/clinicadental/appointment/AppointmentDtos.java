package com.clinicadental.appointment;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.UUID;

public final class AppointmentDtos {
    private AppointmentDtos() {}
    public record CreateRequest(@NotNull UUID serviceId, @NotNull UUID dentistId, @NotNull LocalDateTime startsAt) {}
    public record RescheduleRequest(@NotNull LocalDateTime startsAt) {}
    public record StatusRequest(@NotNull Appointment.Status status) {}
    public record Response(UUID id, UUID serviceId, String serviceName, UUID dentistId, String dentistName,
        String patientName, String patientEmail, LocalDateTime startsAt, Appointment.Status status, String notes) {
        public static Response from(Appointment a) { return new Response(a.getId(), a.getService().getId(), a.getService().getName(),
            a.getDentist().getId(), a.getDentist().getFullName(), a.getPatient().getFirstName()+" "+a.getPatient().getLastName(),
            a.getPatient().getEmail(), a.getStartsAt(), a.getStatus(), a.getNotes()); }
    }
}
