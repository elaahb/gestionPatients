package com.example.patient.Controller;

import com.example.patient.Model.Patients;
import com.example.patient.Model.Seance;
import com.example.patient.Model.Soins;
import com.example.patient.service.SeanceService;
import com.example.patient.service.Soinserv;
import com.example.patient.service.patientserv;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/seances")
public class SeanceController {
    @Autowired
    private SeanceService seanceService;

    @Autowired
    private patientserv patientService;

    @Autowired
    private Soinserv soinService;

    // Afficher la liste des séances
    @GetMapping("/list")
    public String listSeances(Model model) {
        model.addAttribute("seances", seanceService.getAllSeances());
        return "seances/list";
    }

@GetMapping("/add")
public String showAddSeanceForm(@RequestParam("patientId") Long patientId, Model model) {
    Optional<Patients> patientOpt = patientService.findById(patientId);
    if (patientOpt.isPresent()) {
        Patients patient = patientOpt.get();
        model.addAttribute("patient", patient);
        model.addAttribute("soins", soinService.getAllSoins());
        return "patients/add-form"; // <-- correspond au chemin dans templates/patients/
    }
    return "redirect:/patients/list";
}

    // Ajouter une séance via le formulaire
   @PostMapping("/add")
    public String addSeance(@Valid @ModelAttribute Seance seance,
                            BindingResult result,
                            @RequestParam("codeP") Long patientId,
                            @RequestParam("code_soin") Long soinId,
                            Model model) {
        if (result.hasErrors()) {
            model.addAttribute("patients", patientService.getAllPatients());
            model.addAttribute("soins", soinService.getAllSoins());
        return "patients/add-form"; 
        }

        Optional<Patients> patient = patientService.findById(patientId);
        Optional<Soins> soin = soinService.getSoinById(soinId);

        if (patient.isPresent() && soin.isPresent()) {
            seance.setPatient(patient.get());
            seance.setSoin(soin.get());
            seance.setDateSoin(LocalDate.now());
            seanceService.createSeance(seance);
        }

        return "redirect:/patients/list";
    }
    // Afficher le formulaire d'édition de séance
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Optional<Seance> seance = seanceService.getSeanceById(id);
        if (seance.isPresent()) {
            model.addAttribute("seance", seance.get());
            model.addAttribute("patients", patientService.getAllPatients());
            model.addAttribute("soins", soinService.getAllSoins());
            return "seances/edit-form";
        }
        return "redirect:/seances/list";
    }

    // Mettre à jour une séance
    @PostMapping("/update/{id}")
    public String updateSeance(@PathVariable Long id,
                               @Valid @ModelAttribute Seance seance,
                               BindingResult result,
                               @RequestParam("codeP") Long patientId,
                               @RequestParam("code_soin") Long soinId,
                               Model model) {
        if (result.hasErrors()) {
            model.addAttribute("patients", patientService.getAllPatients());
            model.addAttribute("soins", soinService.getAllSoins());
            return "seances/edit-form";
        }

        Optional<Patients> patient = patientService.findById(patientId);
        Optional<Soins> soin = soinService.getSoinById(soinId);

        if (patient.isPresent() && soin.isPresent()) {
            seance.setPatient(patient.get());
            seance.setSoin(soin.get());
            seanceService.updateSeance(id, seance);
        }

        return "redirect:/seances/list";
    }

    // Supprimer une séance
    @GetMapping("/delete/{id}")
    public String deleteSeance(@PathVariable Long id) {
        seanceService.deleteSeance(id);
        return "redirect:/seances/list";
    }

    // API REST pour obtenir toutes les séances
    @ResponseBody
    @GetMapping("/api")
    public List<Seance> getAllSeances() {
        return seanceService.getAllSeances();
    }

    // API REST pour ajouter une séance
    @ResponseBody
    @PostMapping("/api")
    public ResponseEntity<Seance> createSeance(@Valid @RequestBody Seance seance) {
        return ResponseEntity.ok(seanceService.createSeance(seance));
    }


    // Modifier la méthode saveSeance pour qu'elle corresponde au formulaire
    @PostMapping("/save")
    public String saveSeance(
            @RequestParam("patientId") Long patientId,
            @RequestParam("soinId") Long soinId,
            @RequestParam("dateSoin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSoin,
            Model model) {

        Optional<Patients> patientOpt = patientService.findById(patientId);
        Optional<Soins> soinOpt = soinService.getSoinById(soinId);

        if (patientOpt.isPresent() && soinOpt.isPresent()) {
            Seance seance = new Seance();
            seance.setPatient(patientOpt.get());
            seance.setSoin(soinOpt.get());
            seance.setDateSoin(dateSoin);

            seanceService.createSeance(seance);

            // Redirection vers la liste des séances du patient
            return "redirect:/patients/listeSeance?codeP=" + patientId;
        } else {
            // Ajouter un message d'erreur si le patient ou le soin n'est pas trouvé
            model.addAttribute("error", "Patient ou soin non trouvé !");
            return "redirect:/patients/list";
        }
    }
}