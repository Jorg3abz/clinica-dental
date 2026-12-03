package com.clinicadental.catalog;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CatalogSeed {
    @Bean CommandLineRunner seedCatalog(DentalServiceRepository services, DentistRepository dentists) {
        return args -> {
            if (services.count()==0) {
                services.save(new DentalService("Evaluación odontológica", "Evaluación inicial y plan de tratamiento personalizado.", new BigDecimal("80.00")));
                services.save(new DentalService("Limpieza dental", "Profilaxis para remover placa y cuidar la salud de tus encías.", new BigDecimal("120.00")));
                services.save(new DentalService("Blanqueamiento", "Orientación y tratamiento estético para aclarar tu sonrisa.", new BigDecimal("450.00")));
            }
            if (dentists.count()==0) {
                dentists.save(new Dentist("Dra. Ana Martínez", "Odontología general", "8 años de experiencia en salud oral familiar.", "Lunes a viernes · 8:00 a. m. – 5:00 p. m.",Set.of(DayOfWeek.MONDAY,DayOfWeek.TUESDAY,DayOfWeek.WEDNESDAY,DayOfWeek.THURSDAY,DayOfWeek.FRIDAY),LocalTime.of(8,0),LocalTime.of(17,0)));
                dentists.save(new Dentist("Dr. Carlos Ríos", "Ortodoncia", "Especialista en ortodoncia y seguimiento clínico.", "Lunes a sábado · 9:00 a. m. – 6:00 p. m.",Set.of(DayOfWeek.MONDAY,DayOfWeek.TUESDAY,DayOfWeek.WEDNESDAY,DayOfWeek.THURSDAY,DayOfWeek.FRIDAY,DayOfWeek.SATURDAY),LocalTime.of(9,0),LocalTime.of(18,0)));
            } else {
                for(Dentist dentist:dentists.findAll())if(!dentist.hasAvailability()){
                    boolean saturday=dentist.getSchedule().toLowerCase().contains("sábado");
                    Set<DayOfWeek> days=saturday?Set.of(DayOfWeek.MONDAY,DayOfWeek.TUESDAY,DayOfWeek.WEDNESDAY,DayOfWeek.THURSDAY,DayOfWeek.FRIDAY,DayOfWeek.SATURDAY):Set.of(DayOfWeek.MONDAY,DayOfWeek.TUESDAY,DayOfWeek.WEDNESDAY,DayOfWeek.THURSDAY,DayOfWeek.FRIDAY);
                    dentist.update(dentist.getFullName(),dentist.getSpecialty(),dentist.getExperience(),dentist.getSchedule(),days,saturday?LocalTime.of(9,0):LocalTime.of(8,0),saturday?LocalTime.of(18,0):LocalTime.of(17,0));
                    dentists.save(dentist);
                }
            }
            for(DentalService service:services.findAll()){
                boolean migrated=false;
                if(service.getName().equals("Valoración odontológica")&&service.getApproximatePrice().compareTo(new BigDecimal("80000"))==0){service.update("Evaluación odontológica",service.getDescription(),new BigDecimal("80.00"));migrated=true;}
                if(service.getName().equals("Limpieza dental")&&service.getApproximatePrice().compareTo(new BigDecimal("120000"))==0){service.update(service.getName(),service.getDescription(),new BigDecimal("120.00"));migrated=true;}
                if(service.getName().equals("Blanqueamiento")&&service.getApproximatePrice().compareTo(new BigDecimal("450000"))==0){service.update(service.getName(),service.getDescription(),new BigDecimal("450.00"));migrated=true;}
                if(migrated)services.save(service);
            }
        };
    }
}
