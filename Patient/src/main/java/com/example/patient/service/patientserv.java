package com.example.patient.service;

import com.example.patient.Model.Patients;
import com.example.patient.Repisatory.SeanceRepository;
import com.example.patient.Repisatory.patientRep;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class patientserv {
    @Autowired
    private patientRep patientRepository;

    @Autowired
    private SeanceRepository seanceRepository;

    public Patients authenticate(String nomP, String hashedPassword) {
        Patients patient = findByNomP(nomP);
        if (patient != null && patient.getPassword().equals(hashedPassword)) {
            return patient;
        }
        return null;
    }

    public Patients findByNomP(String nomP) {
        return patientRepository.findByNomP(nomP);
    }

    // Ajout d'une méthode pour trouver un patient par email
    public Patients findByEmail(String email) {
        return patientRepository.findByEmail(email);
    }

    @Transactional
    public Patients addPatient(Patients patient) {
        return patientRepository.save(patient);
    }

    public List<Patients> getAllPatients() {
        return patientRepository.findAll();
    }

    public Optional<Patients> findById(Long id) {
        return patientRepository.findById(id);
    }

 public Patients updatePatient(Long id, Patients patientDetails) {
    Optional<Patients> optionalPatient = patientRepository.findById(id);
    if (optionalPatient.isEmpty()) {
        throw new RuntimeException("Patient not found");
    }
    Patients patient = optionalPatient.get();

    patient.setNomP(patientDetails.getNomP());
    patient.setPrenomP(patientDetails.getPrenomP());
    patient.setNumeroP(patientDetails.getNumeroP());
    patient.setEmail(patientDetails.getEmail());

    return patientRepository.save(patient);
}


    @Transactional
    public void deletePatient(Long id) {
        patientRepository.deleteById(id);
    }

    public int getSeanceCount(Long patientId) {
        // Implémentation réelle pour compter les séances
        return seanceRepository.countByPatientCodeP(patientId);
    }

    public int getSoinCount(Long patientId) {
        // Implémentation réelle pour compter les soins distincts
        return seanceRepository.countDistinctSoinsByPatientCodeP(patientId);
    }
}