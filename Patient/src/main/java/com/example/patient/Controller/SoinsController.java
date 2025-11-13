package com.example.patient.Controller;

import com.example.patient.Model.Soins;
import com.example.patient.service.Soinserv;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/soins")
@CrossOrigin(origins = "http://localhost:8080")
public class SoinsController {

    @Autowired
    private Soinserv soinsService;

    // Get all soins
    @GetMapping
    public List<Soins> getAllSoins() {
        return soinsService.getAllSoins();
    }

    // Get a soin by ID
    @GetMapping("/{id}")
    public ResponseEntity<Soins> getSoinById(@PathVariable Long id) {
        Optional<Soins> soin = soinsService.getSoinById(id);
        return soin.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Add a soin (standard endpoint)
    @PostMapping
    public ResponseEntity<Soins> createSoin(@Valid @RequestBody Soins soin) {
        return ResponseEntity.ok(soinsService.createSoin(soin));
    }

    // Add a soin (custom /post endpoint)
    @PostMapping("/post")
    public ResponseEntity<Soins> createSoinPost(@Valid @RequestBody Soins soin) {
        return ResponseEntity.ok(soinsService.createSoin(soin));
    }

    // Update a soin
    @PutMapping("/{id}")
    public ResponseEntity<Soins> updateSoin(@PathVariable Long id, @Valid @RequestBody Soins soinDetails) {
        try {
            Soins updatedSoin = soinsService.updateSoin(id, soinDetails);
            return ResponseEntity.ok(updatedSoin);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Delete a soin
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSoin(@PathVariable Long id) {
        try {
            soinsService.deleteSoin(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}