package com.clinicadental.history;
import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

final class PrescriptionPdf {
    private static final Charset CS=Charset.forName("windows-1252");
    private static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("dd/MM/yyyy '·' HH:mm");
    private record Row(String label,String value){}
    private PrescriptionPdf(){}
    static byte[] create(ClinicalRecordService.Response r){
        List<Row> rows=List.of(new Row("DIAGNÓSTICO",r.diagnosis()),new Row("TRATAMIENTO REALIZADO",r.treatment()),new Row("FÓRMULA INDICADA",empty(r.prescription(),"No se indicaron medicamentos.")),new Row("OBSERVACIONES",empty(r.observations(),"Sin observaciones.")));
        List<String> objects=new ArrayList<>();objects.add("");objects.add("");
        for(int i=0;i<rows.size();i++){}
        String stream=content(r,rows);
        byte[] bytes=stream.getBytes(CS);
        objects.add("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 5 0 R /F2 6 0 R >> >> /Contents 4 0 R >>");
        objects.add("<< /Length "+bytes.length+" >>\nstream\n"+stream+"\nendstream");
        objects.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>");
        objects.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>");
        objects.set(0,"<< /Type /Catalog /Pages 2 0 R >>");objects.set(1,"<< /Type /Pages /Kids [3 0 R] /Count 1 >>");
        ByteArrayOutputStream out=new ByteArrayOutputStream();write(out,"%PDF-1.4\n% Sonrisa clinical document\n");List<Integer> offsets=new ArrayList<>();
        for(int i=0;i<objects.size();i++){offsets.add(out.size());write(out,(i+1)+" 0 obj\n"+objects.get(i)+"\nendobj\n");}
        int xref=out.size();write(out,"xref\n0 6\n0000000000 65535 f \n");for(int n:offsets)write(out,String.format("%010d 00000 n \n",n));
        write(out,"trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n"+xref+"\n%%EOF");return out.toByteArray();
    }
    private static String content(ClinicalRecordService.Response r,List<Row> rows){
        StringBuilder s=new StringBuilder("0.13 0.25 0.20 rg 0 718 595 124 re f\n0.48 0.59 0.31 rg 0 714 595 4 re f\n");
        text(s,48,799,20,"1 1 1","DepuraDent",true);text(s,48,777,9,"0.86 0.91 0.82","CLÍNICA DENTAL",false);
        text(s,355,795,13,"1 1 1","RECETA ODONTOLÓGICA",true);text(s,355,775,8,"0.86 0.91 0.82","HISTORIA CLÍNICA",false);
        s.append("0.96 0.97 0.94 rg 46 643 503 50 re f\n");
        text(s,59,675,7,"0.35 0.43 0.35","PACIENTE",true);text(s,59,657,11,"0.13 0.25 0.20",r.patientName(),true);
        text(s,324,675,7,"0.35 0.43 0.35","FECHA Y HORA",true);text(s,324,657,10,"0.13 0.25 0.20",DATE.format(r.startsAt()),false);
        text(s,48,620,8,"0.42 0.48 0.42","SERVICIO",true);text(s,48,604,10,"0.13 0.25 0.20",r.service(),false);
        text(s,324,620,8,"0.42 0.48 0.42","ODONTÓLOGO",true);text(s,324,604,10,"0.13 0.25 0.20",r.dentist(),false);
        s.append("0.83 0.87 0.81 RG 46 589 m 549 589 l S\n");
        int y=558;
        for(Row row:rows){
            text(s,48,y,9,"0.30 0.42 0.28",row.label(),true);y-=18;
            String value=empty(row.value(),"Sin información registrada.");
            for(String part:value.replace("\r","").split("\n")){String rest=part.trim();if(rest.isEmpty()){y-=5;continue;}while(rest.length()>88){int at=rest.lastIndexOf(' ',88);if(at<30)at=88;text(s,48,y,10,"0.16 0.20 0.17",rest.substring(0,at),false);rest=rest.substring(at).trim();y-=15;}text(s,48,y,10,"0.16 0.20 0.17",rest,false);y-=15;}y-=12;
        }
        s.append("0.48 0.59 0.31 RG 365 91 m 545 91 l S\n");text(s,365,76,8,"0.42 0.48 0.42","Firma y sello del profesional",false);
        s.append("0.83 0.87 0.81 RG 46 54 m 549 54 l S\n");text(s,48,37,8,"0.42 0.48 0.42","Documento generado desde la historia clínica digital",false);
        return s.toString();
    }
    private static String empty(String s,String fallback){return s==null||s.isBlank()?fallback:s;}
    private static void text(StringBuilder b,int x,int y,int size,String color,String value,boolean bold){
        String safe=value==null?"":new String(value.getBytes(CS),CS).replace("\\","\\\\").replace("(","\\(").replace(")","\\)").replace("\r"," ").replace("\n"," ");
        b.append("BT /F").append(bold?"2":"1").append(' ').append(size).append(" Tf ").append(color).append(" rg ").append(x).append(' ').append(y).append(" Td (").append(safe).append(") Tj ET\n");
    }
    private static void write(ByteArrayOutputStream b,String text){b.writeBytes(text.getBytes(CS));}
}