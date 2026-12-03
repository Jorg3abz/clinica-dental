package com.clinicadental.appointment;

import java.time.LocalDateTime;
import java.time.Clock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AppointmentReminderService {
    private final AppointmentRepository appointments;private final ObjectProvider<JavaMailSender> mail;private final String from;private final boolean configured;private final Clock clinicClock;
    public AppointmentReminderService(AppointmentRepository appointments,ObjectProvider<JavaMailSender> mail,@Value("${app.mail-from}") String from,@Value("${spring.mail.host:}") String host,Clock clinicClock){this.appointments=appointments;this.mail=mail;this.from=from;this.configured=!host.isBlank();this.clinicClock=clinicClock;}
    @Scheduled(fixedDelayString="${app.reminders.interval-ms:3600000}") @Transactional
    public void sendReminders(){if(!configured)return;var now=LocalDateTime.now(clinicClock);var items=appointments.findReminderCandidates(Appointment.Status.CONFIRMADA,now.plusHours(23),now.plusHours(25));
        for(var appointment:items){var message=new SimpleMailMessage();message.setFrom(from);message.setTo(appointment.getPatient().getEmail());message.setSubject("Recordatorio de tu cita dental");message.setText("Hola "+appointment.getPatient().getFirstName()+", te esperamos mañana "+appointment.getStartsAt()+" con "+appointment.getDentist().getFullName()+" para "+appointment.getService().getName()+".");mail.ifAvailable(sender->sender.send(message));appointment.markReminderSent();}
    }
}
