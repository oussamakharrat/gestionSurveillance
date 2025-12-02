package org.fsegs.server.controller;

import org.fsegs.server.entity.Enseignant;
import org.fsegs.server.entity.Grade;
import org.fsegs.server.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:5173", "https://localhost:5173"})
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private org.fsegs.server.repository.EnseignantRepository enseignantRepository;
    
    @Autowired
    private org.fsegs.server.repository.GradeRepository gradeRepository;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String role = authentication.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
            String jwt = jwtUtil.generateToken(userDetails.getUsername(), role);

            Map<String, String> response = new HashMap<>();
            response.put("token", jwt);

            return ResponseEntity.ok(response);
        } catch (AuthenticationException e) {
            return ResponseEntity.badRequest().body("Invalid credentials");
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest signupRequest) {
        try {
            // Check if user already exists
            if (enseignantRepository.findByEmail(signupRequest.getEmail()).isPresent()) {
                return ResponseEntity.badRequest().body("User already exists");
            }

            // Create new user
            Enseignant enseignant = new Enseignant();
            enseignant.setNom(signupRequest.getNom());
            enseignant.setPrenom(signupRequest.getPrenom());
            enseignant.setEmail(signupRequest.getEmail());
            enseignant.setPassword(passwordEncoder.encode(signupRequest.getPassword()));
            
            // Set tel (required field) - use provided or default
            enseignant.setTel(signupRequest.getTel() != null && !signupRequest.getTel().isEmpty() 
                ? signupRequest.getTel() 
                : "0600000000");
            
            // Handle Grade entity - REQUIRED field
            if (signupRequest.getGrade() != null && !signupRequest.getGrade().isEmpty()) {
                Grade grade = gradeRepository.findByGrade(signupRequest.getGrade())
                    .orElseThrow(() -> new RuntimeException("Grade not found: " + signupRequest.getGrade()));
                enseignant.setGrade(grade);
            } else {
                // Set default grade (Assistant - ID 3)
                Grade defaultGrade = gradeRepository.findById(3L)
                    .orElseThrow(() -> new RuntimeException("Default grade not found"));
                enseignant.setGrade(defaultGrade);
            }
            
            enseignant.setChargeEnseignement(signupRequest.getChargeEnseignement());
            enseignant.setRole("PROFESSOR"); // Set default role (required field)

            enseignantRepository.save(enseignant);

            return ResponseEntity.ok("User registered successfully");
        } catch (Exception e) {
            e.printStackTrace(); // Log the full stack trace
            return ResponseEntity.status(500).body("Registration failed: " + e.getMessage());
        }
    }

    public static class LoginRequest {
        private String email;
        private String password;

        // Getters and setters
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class SignupRequest {
        private String nom;
        private String prenom;
        private String email;
        private String password;
        private String tel;
        private String grade;
        private int chargeEnseignement;

        // Getters and setters
        public String getNom() { return nom; }
        public void setNom(String nom) { this.nom = nom; }
        public String getPrenom() { return prenom; }
        public void setPrenom(String prenom) { this.prenom = prenom; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getTel() { return tel; }
        public void setTel(String tel) { this.tel = tel; }
        public String getGrade() { return grade; }
        public void setGrade(String grade) { this.grade = grade; }
        public int getChargeEnseignement() { return chargeEnseignement; }
        public void setChargeEnseignement(int chargeEnseignement) { this.chargeEnseignement = chargeEnseignement; }
    }
}