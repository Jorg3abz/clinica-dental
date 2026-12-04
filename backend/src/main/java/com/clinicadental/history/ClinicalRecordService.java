package com.clinicadental.history;

import com.clinicadental.appointment.Appointment;
import com.clinicadental.appointment.AppointmentRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ClinicalRecordService {
    public record Request(String diagnosis,String treatment,String observations,String prescription,BigDecimal amount){}
    public record Response(UUID id,UUID appointmentId,LocalDateTime startsAt,String patientName,String service,String dentist,String diagnosis,String treatment,String observations,String prescription,BigDecimal amount){static Response from(ClinicalRecord r){var a=r.getAppointment();var p=a.getPatient();return new Response(r.getId(),a.getId(),a.getStartsAt(),p.getFirstName()+" "+p.getLastName(),a.getService().getName(),a.getDentist().getFullName(),r.getDiagnosis(),r.getTreatment(),r.getObservations(),r.getPrescription(),r.getAmount());}}
    public record Report(LocalDate from,LocalDate to,long completed,long cancelled,long pending,BigDecimal income){}
    private final ClinicalRecordRepository records;private final AppointmentRepository appointments;
    public ClinicalRecordService(ClinicalRecordRepository records,AppointmentRepository appointments){this.records=records;this.appointments=appointments;}
    @Transactional public Response create(UUID appointmentId,Request req){
        var a=appointments.findById(appointmentId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Cita no encontrada."));
        if(a.getStatus()==Appointment.Status.CANCELADA)throw new ResponseStatusException(HttpStatus.CONFLICT,"No se puede registrar un tratamiento en una cita cancelada.");
        if(records.existsByAppointmentId(appointmentId))throw new ResponseStatusException(HttpStatus.CONFLICT,"La cita ya tiene un historial registrado.");
        a.changeStatus(Appointment.Status.COMPLETADA);
        return Response.from(records.save(new ClinicalRecord(a,req.diagnosis(),req.treatment(),req.observations(),req.prescription(),req.amount()==null?a.getService().getApproximatePrice():req.amount())));
    }
    @Transactional(readOnly=true) public List<Response> own(String email){return records.findPatientRecords(email).stream().map(Response::from).toList();}
    @Transactional(readOnly=true) public Response getOwn(UUID id,String email){return records.findById(id).filter(r->r.getAppointment().getPatient().getEmail().equalsIgnoreCase(email)).map(Response::from).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
    @Transactional(readOnly=true) public Report report(LocalDate from,LocalDate to){
        if(to.isBefore(from))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"El período no es válido.");
        LocalDateTime start=from.atStartOfDay(),end=to.plusDays(1).atStartOfDay().minusNanos(1);
        return new Report(from,to,appointments.countByStatusAndStartsAtBetween(Appointment.Status.COMPLETADA,start,end),
            appointments.countByStatusAndStartsAtBetween(Appointment.Status.CANCELADA,start,end),
            appointments.countByStatusAndStartsAtBetween(Appointment.Status.PENDIENTE,start,end),records.sumCompletedAmount(Appointment.Status.COMPLETADA,start,end));
    }
}
