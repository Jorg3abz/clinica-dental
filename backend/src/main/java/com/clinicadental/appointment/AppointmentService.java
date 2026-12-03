package com.clinicadental.appointment;

import com.clinicadental.auth.Patient;
import com.clinicadental.auth.PatientRepository;
import com.clinicadental.catalog.DentalServiceRepository;
import com.clinicadental.catalog.DentistRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.ObjectProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class AppointmentService {
    private static final Logger log=LoggerFactory.getLogger(AppointmentService.class);
    private final AppointmentRepository appointments; private final PatientRepository patients;
    private final DentalServiceRepository services; private final DentistRepository dentists;
    private final DentistAvailabilityService availability; private final Clock clinicClock;
    private final ObjectProvider<JavaMailSender> mailSender; private final String mailFrom; private final boolean mailConfigured;
    public AppointmentService(AppointmentRepository appointments, PatientRepository patients, DentalServiceRepository services, DentistRepository dentists,
        ObjectProvider<JavaMailSender> mailSender,@Value("${app.mail-from}") String mailFrom,@Value("${spring.mail.host:}") String mailHost,DentistAvailabilityService availability,Clock clinicClock) {
        this.appointments=appointments; this.patients=patients; this.services=services; this.dentists=dentists;this.mailSender=mailSender;this.mailFrom=mailFrom;this.mailConfigured=!mailHost.isBlank();this.availability=availability;this.clinicClock=clinicClock;
    }
    @Transactional
    public AppointmentDtos.Response create(String email, AppointmentDtos.CreateRequest request) {
        Patient patient=patients.findByEmailIgnoreCase(email).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        var service=services.findById(request.serviceId()).filter(com.clinicadental.catalog.DentalService::isActive).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Servicio no disponible."));
        var dentist=dentists.findById(request.dentistId()).filter(d->d.isActive()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Odontólogo no disponible."));
        ensureAvailable(dentist.getId(),request.startsAt());
        Appointment saved=appointments.save(new Appointment(patient,service,dentist,request.startsAt()));
        notify(patient,"Solicitud de cita | Sonrisa Clínica Dental","Recibimos tu solicitud para "+saved.getStartsAt()+" con "+dentist.getFullName()+". Te enviaremos otra confirmación cuando la clínica la apruebe.");
        return AppointmentDtos.Response.from(saved);
    }
    @Transactional(readOnly=true) public List<AppointmentDtos.Response> own(String email) { return appointments.findAllByPatientEmailIgnoreCaseOrderByStartsAtDesc(email).stream().map(AppointmentDtos.Response::from).toList(); }
    @Transactional(readOnly=true) public List<AppointmentDtos.Response> all() { return appointments.findAllByOrderByStartsAtDesc().stream().map(AppointmentDtos.Response::from).toList(); }
    @Transactional public AppointmentDtos.Response reschedule(String email, UUID id, LocalDateTime startsAt, boolean admin) {
        var a=appointments.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        if(!admin && !a.getPatient().getEmail().equalsIgnoreCase(email)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        if(a.getStatus()==Appointment.Status.COMPLETADA || a.getStatus()==Appointment.Status.CANCELADA) throw new ResponseStatusException(HttpStatus.CONFLICT,"No se puede reprogramar una cita cerrada.");
        if(!admin && !startsAt.isAfter(LocalDateTime.now(clinicClock).plusHours(24))) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"La reprogramación debe hacerse con más de 24 horas de anticipación.");
        ensureAvailable(a.getDentist().getId(),startsAt); a.reschedule(startsAt);notify(a.getPatient(),"Cambio solicitado en tu cita | Sonrisa Clínica Dental","La cita fue movida a "+startsAt+". La clínica confirmará el nuevo horario.");return AppointmentDtos.Response.from(a);
    }
    @Transactional public AppointmentDtos.Response changeStatus(UUID id, Appointment.Status status) {
        var a=appointments.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND)); a.changeStatus(status);
        if(status==Appointment.Status.CONFIRMADA)notify(a.getPatient(),"Tu cita está confirmada | Sonrisa Clínica Dental","Tu cita para "+a.getService().getName()+" quedó confirmada para "+a.getStartsAt()+" con "+a.getDentist().getFullName()+".");
        if(status==Appointment.Status.CANCELADA)notify(a.getPatient(),"Actualización de tu cita | Sonrisa Clínica Dental","Tu cita del "+a.getStartsAt()+" fue cancelada. Puedes comunicarte con la clínica si necesitas ayuda.");
        return AppointmentDtos.Response.from(a);
    }
    @Transactional public AppointmentDtos.Response cancel(String email, UUID id, boolean admin) {
        var a=appointments.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        if(!admin && !a.getPatient().getEmail().equalsIgnoreCase(email)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        if(!admin && !a.getStartsAt().isAfter(LocalDateTime.now(clinicClock).plusHours(24))) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"La cancelación debe hacerse con más de 24 horas de anticipación.");
        a.changeStatus(Appointment.Status.CANCELADA);notify(a.getPatient(),"Actualización de tu cita | Sonrisa Clínica Dental","Tu cita del "+a.getStartsAt()+" fue cancelada.");return AppointmentDtos.Response.from(a);
    }
    private void ensureAvailable(UUID dentistId, LocalDateTime date) {
        if(!availability.availableSlots(dentistId,date.toLocalDate()).slots().contains(date.toLocalTime()))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Ese horario no está disponible para el odontólogo seleccionado.");
    }
    private void notify(Patient patient,String subject,String body){
        if(!mailConfigured)return;
        mailSender.ifAvailable(sender->{var message=new SimpleMailMessage();message.setFrom(mailFrom);message.setTo(patient.getEmail());message.setSubject(subject);message.setText("Hola "+patient.getFirstName()+", "+body);try{sender.send(message);}catch(MailException exception){log.warn("No se pudo enviar una notificación de cita por correo.");}});
    }
}
