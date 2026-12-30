package com.Journalsystem.Journalsystem.Repository;

import com.Journalsystem.Journalsystem.Entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface PatientRepo extends JpaRepository<Patient, Integer> {

    // Gammal metod (kan vara kvar om du vill söka på gamla IDt senare)
    @Query(value = "SELECT * FROM patients WHERE USER_ID = :userId", nativeQuery = true)
    Patient findByUserId(@Param("userId") Long userId);

    // NY METOD: Söker på Keycloak UUID (String)
    @Query(value = "SELECT * FROM patients WHERE keycloak_id = :keycloakId", nativeQuery = true)
    Patient findByKeycloakId(@Param("keycloakId") String keycloakId);

    @Query(value = "SELECT * FROM patients", nativeQuery = true)
    List<Patient> findAllPatients();
}