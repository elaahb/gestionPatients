package com.example.patient.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List; // <-- AJOUTE CETTE LIGNE

@Entity

public class  Seance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Le patient est obligatoire")
    @ManyToOne
    @JoinColumn(name = "codeP")
    private Patients patient;

    @NotNull(message = "Le soin est obligatoire")
    @ManyToOne
    @JoinColumn(name = "code_soin")
    private Soins soin;

    @NotNull(message = "La date est obligatoire")
    private LocalDate dateSoin;
    // Constructeurs
    public Seance() {
    }

    public Seance(Patients patient, Soins soin, LocalDate dateSoin) {
        this.patient = patient;
        this.soin = soin;
        this.dateSoin = dateSoin;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Patients getPatient() {
        return patient;
    }

    public void setPatient(Patients patient) {
        this.patient = patient;
    }

    public Soins getSoin() {
        return soin;
    }

    public void setSoin(Soins soin) {
        this.soin = soin;
    }

    public LocalDate getDateSoin() {
        return dateSoin;
    }

    public void setDateSoin(LocalDate dateSoin) {
        this.dateSoin = dateSoin;
    }
}
