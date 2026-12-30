package com.Journalsystem.Journalsystem.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "patients")
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private int id;

    @Column(name = "FIRST_NAME")
    private String firstName;

    @Column(name = "LAST_NAME")
    private String lastName;

    @Column(name = "PERSONAL_NUMBER")
    private String personalNumber;

    // KVAR: Vi behåller denna för framtida koppling till din lokala Users-tabell.
    // Vi tog bort 'nullable = false' så den får vara tom (null) tills vidare.
    @Column(name = "user_id")
    private Long userId;

    // NYTT: Denna använder vi för Keycloak-kopplingen (UUID)
    @Column(name = "keycloak_id", unique = true)
    private String keycloakId;

    @JsonManagedReference("patient-observations")
    @OneToMany(mappedBy = "patient", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Observation> observations = new ArrayList<>();

    @JsonManagedReference("patient-conditions")
    @OneToMany(mappedBy = "patient", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Condition> conditions = new ArrayList<>();
}