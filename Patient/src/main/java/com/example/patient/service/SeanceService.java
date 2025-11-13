package com.example.patient.service;

import com.example.patient.Model.Patients;
import com.example.patient.Model.Seance;
import com.example.patient.Repisatory.SeanceRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SeanceService {
    
    @Autowired
    private SeanceRepository seanceRepository;

    public List<Seance> getAllSeances() {
        return seanceRepository.findAll();
    }

    public Optional<Seance> getSeanceById(Long id) {
        return seanceRepository.findById(id);
    }

    @Transactional
    public Seance createSeance(Seance seance) {
        return seanceRepository.save(seance);
    }

    @Transactional
    public Seance updateSeance(Long id, Seance seanceDetails) {
        Seance seance = seanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Séance non trouvée"));

        seance.setPatient(seanceDetails.getPatient());
        seance.setSoin(seanceDetails.getSoin());
        seance.setDateSoin(seanceDetails.getDateSoin());

        return seanceRepository.save(seance);
    }

    @Transactional
    public void deleteSeance(Long id) {
        Seance seance = seanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Séance non trouvée"));
        seanceRepository.delete(seance);
    }

    public List<Seance> getSeancesByPatientId(Long patientId) {
        // Cette méthode devrait être implémentée dans le repository
        // Mais pour l'instant, on peut filtrer les résultats ici
        return seanceRepository.findAll().stream()
                .filter(seance -> seance.getPatient().getCodeP().equals(patientId))
                .toList();
    }
   public List<Seance> findByPatient(Patients patient) {
    return seanceRepository.findByPatient(patient);
} 
}