package com.example.patient.Repisatory;

import com.example.patient.Model.Patients;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface patientRep extends JpaRepository<Patients, Long> {
    Patients findByNomP(String nomP);
    Patients findByEmail(String email);
}