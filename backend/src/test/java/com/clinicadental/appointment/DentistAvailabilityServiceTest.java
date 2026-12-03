package com.clinicadental.appointment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.clinicadental.catalog.Dentist;
import com.clinicadental.catalog.DentistRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class DentistAvailabilityServiceTest {
    @Mock DentistRepository dentists;
    @Mock AppointmentRepository appointments;
    @Mock DentistAvailabilityBlockRepository blocks;

    private DentistAvailabilityService service;
    private Dentist dentist;
    private UUID dentistId;

    @BeforeEach
    void setUp() {
        dentistId = UUID.randomUUID();
        dentist = new Dentist("Dra. Ana Martínez", "Odontología general", "8 años", "Lunes · 9:00 a. m. – 11:00 a. m.",
            Set.of(java.time.DayOfWeek.MONDAY), LocalTime.of(9, 0), LocalTime.of(11, 0));
        ReflectionTestUtils.setField(dentist, "id", dentistId);
        service = new DentistAvailabilityService(dentists, appointments, blocks,
            Clock.fixed(Instant.parse("2030-01-01T12:00:00Z"), ZoneId.of("America/Lima")));
    }

    @Test
    void availableSlotsExcludeBookedBlockedAndNonWorkingTimes() {
        LocalDate monday = LocalDate.of(2030, 4, 1);
        when(dentists.findById(dentistId)).thenReturn(Optional.of(dentist));
        Appointment booked = org.mockito.Mockito.mock(Appointment.class);
        when(booked.getStartsAt()).thenReturn(monday.atTime(9, 30));
        when(appointments.findAllByDentistIdAndStartsAtGreaterThanEqualAndStartsAtLessThanAndStatusNot(
            dentistId, monday.atStartOfDay(), monday.plusDays(1).atStartOfDay(), Appointment.Status.CANCELADA))
            .thenReturn(List.of(booked));
        when(blocks.findOverlappingDay(dentistId, monday.atStartOfDay(), monday.plusDays(1).atStartOfDay()))
            .thenReturn(List.of(new DentistAvailabilityBlock(dentist, monday.atTime(10, 0), monday.atTime(10, 30), "Capacitación")));

        DentistAvailabilityService.SlotResponse response = service.availableSlots(dentistId, monday);
        DentistAvailabilityService.SlotResponse sunday = service.availableSlots(dentistId, monday.plusDays(6));

        assertEquals(List.of(LocalTime.of(9, 0), LocalTime.of(10, 30)), response.slots());
        assertEquals(List.of(), sunday.slots());
    }
}
