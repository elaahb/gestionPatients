package com.example.patient.Controller;

import com.example.patient.Model.Patients;
import com.example.patient.Model.Seance;
import com.example.patient.service.SeanceService;
import com.example.patient.service.patientserv;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/patients")
public class PatientController {
    @Autowired
    private patientserv patientService;

    @Autowired
    private SeanceService seanceService;

    // Utility method to hash passwords using SHA-256
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    // Show login form
    @GetMapping("/login")
    public String showLoginForm() {
        return "patients/login";
    }

    // Handle login
    @PostMapping("/login")
    public String loginPatient(@RequestParam("email") String email,
                               @RequestParam String password,
                               Model model) {
        Patients patient = patientService.findByEmail(email);

        if (patient != null && patient.getPassword().equals(hashPassword(password))) {
            model.addAttribute("patient", patient);
            model.addAttribute("seanceCount", patientService.getSeanceCount(patient.getCodeP()));
            model.addAttribute("soinCount", patientService.getSoinCount(patient.getCodeP()));
            return "redirect:/patients/dashboard?nomp=" + patient.getNomP();
        } else {
            model.addAttribute("error", "Email ou mot de passe incorrect !");
            return "patients/login";
        }
    }

    // Show signup form
    @GetMapping("/signup")
    public String showSignupForm(Model model) {
        model.addAttribute("patient", new Patients());
        return "patients/signup";
    }

    // Handle registration
    @PostMapping("/signup")
    public String register(@Valid @ModelAttribute Patients patient,
                           BindingResult result,
                           Model model,
                           @RequestParam(value = "confirmPassword", required = false) String confirmPassword) {

        if (result.hasErrors()) {
            model.addAttribute("error", "Veuillez vérifier les informations saisies.");
            return "patients/signup";
        }

        // Vérifier si les mots de passe correspondent
        if (confirmPassword != null && !confirmPassword.equals(patient.getPassword())) {
            model.addAttribute("error", "Les mots de passe ne correspondent pas.");
            return "patients/signup";
        }

        // Vérifier si l'email existe déjà
        Patients existingPatient = patientService.findByEmail(patient.getEmail());
        if (existingPatient != null) {
            model.addAttribute("error", "Cet email est déjà utilisé.");
            return "patients/signup";
        }

        // Hasher le mot de passe et enregistrer
        patient.setPassword(hashPassword(patient.getPassword()));
        patientService.addPatient(patient);

        model.addAttribute("success", "Inscription réussie !");
        return "redirect:/patients/login";
    }

    // Show dashboard
    @GetMapping("/dashboard")
    public String showDashboard(@RequestParam("nomp") String nomP, Model model) {
        Patients patient = patientService.findByNomP(nomP);
        if (patient != null) {
            model.addAttribute("patient", patient);
            model.addAttribute("seanceCount", patientService.getSeanceCount(patient.getCodeP()));
            model.addAttribute("soinCount", patientService.getSoinCount(patient.getCodeP()));
            return "patients/dashboard";
        } else {
            model.addAttribute("error", "Patient non trouvé!");
            return "patients/login";
        }
    }

    @GetMapping("/testlist")
    @ResponseBody
    public List<Patients> testList() {
        return patientService.getAllPatients();
    }

    @GetMapping("/list")
    public String showPatients(Model model) {
        model.addAttribute("patients", patientService.getAllPatients());
        return "patients/list";
    }

    // Show add patient form - MÉTHODE PRINCIPALE POUR AFFICHER LE FORMULAIRE D'AJOUT
    @GetMapping("/add-form")
    public String showAddForm(Model model) {
        model.addAttribute("patient", new Patients());
        return "patients/add-patient-form"; // Utilise le nouveau template
    }

    // Méthode unique pour ajouter un patient
    @PostMapping("/save")
    public String savePatient(@Valid @ModelAttribute("patient") Patients patient,
                              BindingResult result,
                              Model model,
                              @RequestParam(value = "confirmPassword", required = false) String confirmPassword,
                              RedirectAttributes redirectAttributes) {

        // Validation des entrées
        if (result.hasErrors()) {
            return "patients/add-patient-form";
        }

        // Vérifier si les mots de passe correspondent
        if (confirmPassword != null && !confirmPassword.equals(patient.getPassword())) {
            model.addAttribute("error", "Les mots de passe ne correspondent pas.");
            return "patients/add-patient-form";
        }

        // Vérifier si l'email existe déjà
        Patients existingPatient = patientService.findByEmail(patient.getEmail());
        if (existingPatient != null) {
            model.addAttribute("error", "Cet email est déjà utilisé.");
            return "patients/add-patient-form";
        }

        // Hasher le mot de passe avant de l'enregistrer
        patient.setPassword(hashPassword(patient.getPassword()));
        patientService.addPatient(patient);

        redirectAttributes.addFlashAttribute("successMessage", "Patient ajouté avec succès !");
        return "redirect:/patients/list";
    }

    // View patient details
    @GetMapping("/view/{id}")
    public String viewPatient(@PathVariable Long id, Model model) {
        Patients patient = patientService.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found"));
        model.addAttribute("patient", patient);
        return "patients/view-patient";
    }

    // Show edit patient form
@GetMapping("/edit/{id}")
public String showEditForm(@PathVariable Long id, Model model) {
    Patients patient = patientService.findById(id)
            .orElseThrow(() -> new RuntimeException("Patient non trouvé avec l'id: " + id));
    model.addAttribute("patient", patient);
    return "patients/edit-form";
}


    // Update patient
   @PostMapping("/update")
public String updatePatient(@Valid @ModelAttribute("patient") Patients patientDetails,
                          BindingResult result,
                          Model model,
                          RedirectAttributes redirectAttributes) {
    if (result.hasErrors()) {
        return "patients/edit-form";
    }
    try {
        Patients existingPatient = patientService.findById(patientDetails.getCodeP())
                .orElseThrow(() -> new RuntimeException("Patient non trouvé"));

        // Vérification email unique
        Patients patientWithSameEmail = patientService.findByEmail(patientDetails.getEmail());
        if (patientWithSameEmail != null && !patientWithSameEmail.getCodeP().equals(existingPatient.getCodeP())) {
            model.addAttribute("error", "Cet email est déjà utilisé par un autre patient");
            return "patients/edit-form";
        }

        // Mise à jour champs modifiables
        existingPatient.setNomP(patientDetails.getNomP());
        existingPatient.setPrenomP(patientDetails.getPrenomP());
        existingPatient.setNumeroP(patientDetails.getNumeroP());
        existingPatient.setEmail(patientDetails.getEmail());

        // Sauvegarder
        patientService.updatePatient(existingPatient.getCodeP(), existingPatient);

        redirectAttributes.addFlashAttribute("successMessage", "Patient mis à jour avec succès !");
        return "redirect:/patients/list";
    } catch (Exception e) {
        model.addAttribute("error", "Erreur lors de la mise à jour: " + e.getMessage());
        return "patients/edit-form";
    }
}

    // REST API with Basic Auth for Postman
    // API endpoint for authentication
    @ResponseBody
    @PostMapping("/auth")
    public ResponseEntity<?> apiAuthenticate(@RequestBody Map<String, String> credentials) {
        String email = credentials.get("email");
        String password = credentials.get("password");

        if (email == null || password == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email and password are required");
        }

        Patients patient = patientService.findByEmail(email);

        if (patient != null && patient.getPassword().equals(hashPassword(password))) {
            return ResponseEntity.ok().body(Map.of("message", "Authentication successful", "patientId", patient.getCodeP()));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }
    }

    // REST API: Get all patients
    @ResponseBody
    @GetMapping("/getpatient")
    public ResponseEntity<List<Patients>> apiGetAllPatients() {
        return ResponseEntity.ok(patientService.getAllPatients());
    }

    // REST API: Add a patient
    @ResponseBody
    @PostMapping("/api")
    public ResponseEntity<?> apiAddPatient(@Valid @RequestBody Patients patient, BindingResult result) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body("Validation error");
        }

        if (patientService.findByEmail(patient.getEmail()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already exists");
        }

        patient.setPassword(hashPassword(patient.getPassword()));
        return ResponseEntity.ok(patientService.addPatient(patient));
    }

    // REST API: Update patient
    @ResponseBody
    @PutMapping("/api/{id}")
    public ResponseEntity<?> updatePatient(@PathVariable Long id, @Valid @RequestBody Patients patientDetails, BindingResult result) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body("Validation error");
        }
        try {
            patientDetails.setPassword(hashPassword(patientDetails.getPassword()));
            Patients updatedPatient = patientService.updatePatient(id, patientDetails);
            return ResponseEntity.ok(updatedPatient);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // REST API: Delete patient
    @ResponseBody
    @DeleteMapping("/api/{id}")
    public ResponseEntity<Void> deletePatient(@PathVariable Long id) {
        patientService.deletePatient(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/listeSeance")
    public String showListeSeance(@RequestParam(value = "nomp", required = false) String nomP, Model model) {
        if (nomP == null) {
            return "redirect:/patients/login";
        }
        Patients patient = patientService.findByNomP(nomP);
        if (patient == null) {
            return "redirect:/patients/login";
        }
        model.addAttribute("patient", patient);
        List<Seance> seances = seanceService.findByPatient(patient);
        model.addAttribute("seances", seances);
        model.addAttribute("seanceCount", patientService.getSeanceCount(patient.getCodeP()));
        model.addAttribute("soinCount", patientService.getSoinCount(patient.getCodeP()));
        return "patients/listeSeance";
    }
}