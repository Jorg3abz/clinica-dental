package com.clinicadental.appointment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.clinicadental.auth.Patient;
import com.clinicadental.auth.PatientRepository;
import com.clinicadental.catalog.DentalService;
import com.clinicadental.catalog.DentalServiceRepository;
import com.clinicadental.catalog.Dentist;
import com.clinicadental.catalog.DentistRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {
    @Mock AppointmentRepository appointments;
    @Mock PatientRepository patients;
    @Mock DentalServiceRepository services;
    @Mock DentistRepository dentists;
    @Mock DentistAvailabilityService availability;
    @Mock ObjectProvider<JavaMailSender> mailSender;

    @Test
    void createPersistsAppointmentWhenSelectedDentistHasTheRequestedSlot() {
        UUID patientId = UUID.randomUUID();
        UUID serviceId = UUID.randomUUID();
        UUID dentistId = UUID.randomUUID();
        Patient patient = new Patient("Ana", "Pérez", "ana@correo.pe", "hash");
        DentalService dentalService = new DentalService("Limpieza", "Profilaxis", new BigDecimal("120.00"));
        Dentist dentist = new Dentist("Dra. Ana Martínez", "Odontología general", "8 años", "Lunes · 9:00 a. m. – 5:00 p. m.",
            Set.of(java.time.DayOfWeek.MONDAY), java.time.LocalTime.of(9, 0), java.time.LocalTime.of(17, 0));
        ReflectionTestUtils.setField(patient, "id", patientId);
        ReflectionTestUtils.setField(dentalService, "id", serviceId);
        ReflectionTestUtils.setField(dentist, "id", dentistId);
        LocalDateTime startsAt = LocalDate.of(2030, 4, 1).atTime(9, 30);

        when(patients.findByEmailIgnoreCase("ana@correo.pe")).thenReturn(Optional.of(patient));
        when(services.findById(serviceId)).thenReturn(Optional.of(dentalService));
        when(dentists.findById(dentistId)).thenReturn(Optional.of(dentist));
        when(availability.availableSlots(dentistId, startsAt.toLocalDate())).thenReturn(
            new DentistAvailabilityService.SlotResponse(dentistId, startsAt.toLocalDate(), List.of(startsAt.toLocalTime())));
        when(appointments.save(any(Appointment.class))).thenAnswer(call -> {
            Appointment appointment = call.getArgument(0);
            ReflectionTestUtils.setField(appointment, "id", UUID.randomUUID());
            return appointment;
        });
        AppointmentService service = new AppointmentService(appointments, patients, services, dentists, mailSender,
            "no-reply@clinica.example", "", availability, Clock.system(ZoneId.of("America/Lima")));

        AppointmentDtos.Response response = service.create("ana@correo.pe",
            new AppointmentDtos.CreateRequest(serviceId, dentistId, startsAt));

        ArgumentCaptor<Appointment> savedAppointment = ArgumentCaptor.forClass(Appointment.class);
        verify(appointments).save(savedAppointment.capture());
        assertEquals(startsAt, savedAppointment.getValue().getStartsAt());
        assertEquals("Limpieza", response.serviceName());
        assertEquals("Dra. Ana Martínez", response.dentistName());
        assertEquals(Appointment.Status.PENDIENTE, response.status());
    }
}
