package com.Journalsystem.Journalsystem.Repository;

import com.Journalsystem.Journalsystem.Entity.Condition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ConditionRepo extends JpaRepository<Condition, Integer> {
    @Query(value = "SELECT * FROM conditions WHERE patient_id = :patientId", nativeQuery = true)
    List<Condition> findAllByPatientId(@Param("patientId") int patientId);
}
