package com.Journalsystem.Journalsystem.Service;

import com.Journalsystem.Journalsystem.DTO.RegPatient;
import com.Journalsystem.Journalsystem.Entity.Condition;
import com.Journalsystem.Journalsystem.Entity.Observation;
import com.Journalsystem.Journalsystem.Entity.Patient;
import com.Journalsystem.Journalsystem.Repository.ConditionRepo;
import com.Journalsystem.Journalsystem.Repository.ObservationRepo;
import com.Journalsystem.Journalsystem.Repository.PatientRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class JournalService {

    private final PatientRepo patientRepo;
    private final ObservationRepo observationRepo;
    private final ConditionRepo conditionRepo;

    public JournalService(PatientRepo patientRepo, ObservationRepo observationRepo, ConditionRepo conditionRepo) {
        this.patientRepo = patientRepo;
        this.observationRepo = observationRepo;
        this.conditionRepo = conditionRepo;
    }

    // ÄNDRAT: Tar emot String keycloakId
    @Transactional
    public String savePatientProfile(RegPatient req, String keycloakId) {
        var patient = new Patient();
        patient.setFirstName(req.getFirstName());
        patient.setLastName(req.getLastName());
        patient.setPersonalNumber(req.getPersonalNumber());

        // Sparar Keycloak UUID
        patient.setKeycloakId(keycloakId);

        // userId lämnas tom (null) tills vidare.
        // (Vill du koppla ihop det med lokala tabellen senare gör du det här)

        patientRepo.save(patient);
        return "Success";
    }

    // ÄNDRAT: practitionerId är nu String
    @Transactional
    public String addObservation(int patientId, String practitionerId, String notes) {
        var patient = patientRepo.findById(patientId).orElse(null);
        if (patient == null) return "Patient-Not-Found";

        var obs = new Observation();
        obs.setPatient(patient);
        obs.setPractitionerId(practitionerId); // Sparar UUID
        obs.setObservedAt(LocalDateTime.now());
        obs.setNotes(notes);

        observationRepo.save(obs);
        return "Success";
    }

    @Transactional
    public String updateObservation(int observationId, String newNotes) {
        var observation = observationRepo.findById(observationId).orElse(null);
        if (observation != null) {
            observation.setNotes(newNotes);
            observationRepo.save(observation);
            return "Success";
        }
        return "Observation-Not-Found";
    }

    // ÄNDRAT: diagnosedById är nu String
    @Transactional
    public String addCondition(int patientId, String diagnosedById, String diagnosedCondition) {
        var patient = patientRepo.findById(patientId).orElse(null);
        if (patient == null) return "Patient-Not-Found";

        if (diagnosedCondition == null || diagnosedCondition.trim().isEmpty()) {
            return "Condition-Required";
        }

        var cond = new Condition();
        cond.setPatient(patient);
        cond.setDiagnosedById(diagnosedById); // Sparar UUID
        cond.setDiagnosedCondition(diagnosedCondition.trim());
        cond.setDiagnosedAt(LocalDateTime.now());

        conditionRepo.save(cond);
        return "Success";
    }

    public List<Patient> listAllPatients() {
        return patientRepo.findAllPatients();
    }

    @Transactional(readOnly = true)
    public Patient getPatientDetails(int patientId) {
        var patient = patientRepo.findById(patientId).orElse(null);
        if (patient == null) return null;

        var observations = observationRepo.findAllByPatientId(patientId);
        var conditions = conditionRepo.findAllByPatientId(patientId);

        patient.setObservations(observations);
        patient.setConditions(conditions);
        return patient;
    }

    // ÄNDRAT: Söker på keycloakId (String)
    @Transactional(readOnly = true)
    public Patient getMyDetails(String keycloakId) {
        if (keycloakId == null) return null;

        // Använder nya repo-metoden
        var patient = patientRepo.findByKeycloakId(keycloakId);
        if (patient == null) return null;

        var observations = observationRepo.findAllByPatientId(patient.getId());
        var conditions = conditionRepo.findAllByPatientId(patient.getId());

        patient.setObservations(observations);
        patient.setConditions(conditions);
        return patient;
    }

    public boolean patientExistsById(int id) {
        return patientRepo.existsById(id);
    }
}