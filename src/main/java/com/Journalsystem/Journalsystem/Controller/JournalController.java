package com.Journalsystem.Journalsystem.Controller;

import com.Journalsystem.Journalsystem.DTO.RegPatient;
import com.Journalsystem.Journalsystem.Entity.Patient;
import com.Journalsystem.Journalsystem.Service.JournalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class JournalController {

    @Autowired
    private JournalService journalService;

    // ÄNDRAT: Ingen userId i URL, tar från token
    @PostMapping("/patient/profile")
    public String createPatientProfile(
            @RequestBody RegPatient req,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            // Hämta UUID-strängen direkt
            String keycloakId = jwt.getSubject();
            return journalService.savePatientProfile(req, keycloakId);
        } catch (Exception e) {
            e.printStackTrace();
            return "Error";
        }
    }

    @GetMapping("/patients")
    public List<Patient> listPatients(@AuthenticationPrincipal Jwt jwt) {
        return journalService.listAllPatients();
    }

    @GetMapping("/patient/{id}")
    public Object getPatientDetails(
            @PathVariable int id,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            Patient patient = journalService.getPatientDetails(id);
            if (patient == null) {
                return journalService.patientExistsById(id) ? "Forbidden" : "Patient-Not-Found";
            }
            return patient;
        } catch (Exception e) {
            e.printStackTrace();
            return "Error";
        }
    }

    @GetMapping("/patient/me")
    public Object getMyDetails(@AuthenticationPrincipal Jwt jwt) {
        try {
            // ÄNDRAT: Använder String direkt
            String keycloakId = jwt.getSubject();
            Patient patient = journalService.getMyDetails(keycloakId);
            return patient != null ? patient : "Patient-Not-Found";
        } catch (Exception e) {
            e.printStackTrace();
            return "Error";
        }
    }

    @PostMapping("/observation/add")
    public String addObservation(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            int patientId = Integer.parseInt(body.get("patientId"));

            // ÄNDRAT: Hämta personalens UUID (String)
            String practitionerId = jwt.getSubject();

            String notes = body.getOrDefault("notes", "");
            return journalService.addObservation(patientId, practitionerId, notes);
        } catch (Exception e) {
            e.printStackTrace();
            return "Error";
        }
    }

    @PostMapping("/condition/add")
    public String addCondition(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            int patientId = Integer.parseInt(body.get("patientId"));

            // ÄNDRAT: Hämta läkarens UUID (String)
            String diagnosedById = jwt.getSubject();

            String diagnosedCondition = body.getOrDefault("diagnosedCondition", "").trim();
            return journalService.addCondition(patientId, diagnosedById, diagnosedCondition);
        } catch (Exception e) {
            e.printStackTrace();
            return "Error";
        }
    }

    @PutMapping("/observation/update/{id}")
    public String updateObservation(
            @PathVariable int id,
            @RequestBody String newNotes,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            return journalService.updateObservation(id, newNotes);
        } catch (Exception e) {
            e.printStackTrace();
            return "Error";
        }
    }
}