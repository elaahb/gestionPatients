package com.example.patient.service;
import com.example.patient.Model.Soins;
import com.example.patient.Repisatory.SoinRepository;
import com.example.patient.service.Soinserv;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Service

public class Soinserv {

    @Autowired
    private SoinRepository soinRepository;


    public List<Soins> getAllSoins() {
        return soinRepository.findAll();
    }


    public Optional<Soins> getSoinById(Long id) {
        return soinRepository.findById(id);
    }


    @Transactional
    public Soins createSoin(Soins soin) {
        return soinRepository.save(soin);
    }


    @Transactional
    public Soins updateSoin(Long id, Soins soinDetails) {
        Soins soin = soinRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Soin not found"));
        soin.setDesignation(soinDetails.getDesignation());
        return soinRepository.save(soin);
    }


    @Transactional
    public void deleteSoin(Long id) {
        Soins soin = soinRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Soin not found"));
        soinRepository.delete(soin);
    }

}
