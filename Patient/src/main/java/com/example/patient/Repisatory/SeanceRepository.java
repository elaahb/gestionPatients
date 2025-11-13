package com.example.patient.Repisatory;

import com.example.patient.Model.Patients;
import com.example.patient.Model.Seance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SeanceRepository extends JpaRepository<Seance, Long> {
List<Seance> findByPatient(Patients patient);
    int countByPatientCodeP(Long patientId);

    // Compte le nombre de soins distincts pour un patient
    @Query("SELECT COUNT(DISTINCT s.soin.codeSoin) FROM Seance s WHERE s.patient.codeP = :patientId")
    int countDistinctSoinsByPatientCodeP(@Param("patientId") Long patientId);
}