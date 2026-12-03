package com.clinicadental.catalog;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DentistRepository extends JpaRepository<Dentist, UUID> {
    List<Dentist> findAllByActiveTrueOrderByFullNameAsc();
}
