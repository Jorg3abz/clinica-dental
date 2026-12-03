package com.clinicadental.auth;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface PatientRepository extends JpaRepository<Patient, UUID> {
    Optional<Patient> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    java.util.List<Patient> findAllByOrderByCreatedAtDesc();
    @Modifying @Transactional
    @Query("update Patient p set p.passwordHash = :hash where p.id = :id")
    int updatePasswordHash(@Param("id") UUID id, @Param("hash") String hash);
}
