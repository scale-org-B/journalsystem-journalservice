// src/main/java/com/Journalsystem/Journalsystem/Repository/ObservationRepo.java
package com.Journalsystem.Journalsystem.Repository;

import com.Journalsystem.Journalsystem.Entity.Observation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ObservationRepo extends JpaRepository<Observation, Integer> {
    @Query(value = "SELECT * FROM observations WHERE patient_id = :patientId", nativeQuery = true)
    List<Observation> findAllByPatientId(@Param("patientId") int patientId);
}
