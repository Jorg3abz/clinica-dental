package com.clinicadental.history;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

@RestController
public class ClinicalRecordController {
    public record CreateRequest(@NotBlank String diagnosis,@NotBlank String treatment,String observations,String prescription,@DecimalMin("0") java.math.BigDecimal amount){}
    private final ClinicalRecordService service;
    public ClinicalRecordController(ClinicalRecordService service){this.service=service;}
    @PostMapping("/api/admin/citas/{appointmentId}/historial") @org.springframework.web.bind.annotation.ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public ClinicalRecordService.Response create(@PathVariable UUID appointmentId,@Valid @RequestBody CreateRequest req){return service.create(appointmentId,new ClinicalRecordService.Request(req.diagnosis(),req.treatment(),req.observations(),req.prescription(),req.amount()));}
    @GetMapping("/api/paciente/historial") public List<ClinicalRecordService.Response> own(Authentication auth){return service.own(auth.getName());}
    @GetMapping("/api/paciente/historial/{id}") public ClinicalRecordService.Response one(Authentication auth,@PathVariable UUID id){return service.getOwn(id,auth.getName());}
    @GetMapping("/api/admin/reportes") public ClinicalRecordService.Report report(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate desde,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate hasta){return service.report(desde,hasta);}
    @GetMapping(value="/api/paciente/historial/{id}/receta.pdf",produces="application/pdf")
    public ResponseEntity<byte[]> prescription(Authentication auth,@PathVariable UUID id){var r=service.getOwn(id,auth.getName());
        byte[] pdf=pdf(List.of("Sonrisa Clinica Dental","RECETA MEDICA","Paciente: "+auth.getName(),"Fecha: "+r.startsAt(),"Odontologo: "+r.dentist(),"Diagnostico: "+r.diagnosis(),"Tratamiento: "+r.treatment(),"Formula: "+(r.prescription()==null?"Sin medicamentos formulados":r.prescription()),"Observaciones: "+(r.observations()==null?"-":r.observations())));
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=receta-"+id+".pdf").contentType(MediaType.APPLICATION_PDF).body(pdf);
    }
    private static byte[] pdf(List<String> lines){
        StringBuilder stream=new StringBuilder("BT\n/F1 12 Tf\n50 790 Td\n15 TL\n");
        for(String line:lines){String clean=Normalizer.normalize(line,Normalizer.Form.NFD).replaceAll("\\p{M}","").replaceAll("[^\\x20-\\x7E]","?").replace("\\","\\\\").replace("(","\\(").replace(")","\\)");
            for(int i=0;i<clean.length();i+=85)stream.append("(").append(clean, i, Math.min(i+85,clean.length())).append(") Tj\nT*\n");}
        stream.append("ET");String content=stream.toString();
        List<String> objects=List.of("<< /Type /Catalog /Pages 2 0 R >>","<< /Type /Pages /Kids [3 0 R] /Count 1 >>","<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 842] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>","<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>","<< /Length "+content.getBytes(StandardCharsets.US_ASCII).length+" >>\nstream\n"+content+"\nendstream");
        StringBuilder out=new StringBuilder("%PDF-1.4\n");List<Integer> offsets=new ArrayList<>();
        for(int i=0;i<objects.size();i++){offsets.add(out.toString().getBytes(StandardCharsets.US_ASCII).length);out.append(i+1).append(" 0 obj\n").append(objects.get(i)).append("\nendobj\n");}
        int xref=out.toString().getBytes(StandardCharsets.US_ASCII).length;out.append("xref\n0 6\n0000000000 65535 f \n");for(int offset:offsets)out.append(String.format("%010d 00000 n \n",offset));out.append("trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n").append(xref).append("\n%%EOF");return out.toString().getBytes(StandardCharsets.US_ASCII);
    }
}
