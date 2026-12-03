package com.clinicadental.catalog;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DentalServiceRepository extends JpaRepository<DentalService, UUID> {
    List<DentalService> findAllByActiveTrueOrderByNameAsc();
    List<DentalService> findAll();
    boolean existsByNameIgnoreCase(String name);
}
