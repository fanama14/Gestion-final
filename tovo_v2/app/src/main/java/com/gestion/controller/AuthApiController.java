package com.gestion.controller;

import com.gestion.dto.LoginRequest;
import com.gestion.dto.LoginResponse;
import com.gestion.entity.Utilisateur;
import com.gestion.repository.UtilisateurRepository;
import com.gestion.security.JwtTokenUtil;
import com.gestion.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthApiController {

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtTokenUtil jwtTokenUtil;
    private final UtilisateurRepository utilisateurRepository;

    /**
     * Endpoint de connexion pour obtenir un token JWT
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        log.info("Tentative de connexion pour: {}", loginRequest.getEmail());

        try {
            // Authentifier l'utilisateur
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()
                    )
            );

            // Charger les détails de l'utilisateur
            UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getEmail());

            // Générer le token JWT
            String token = jwtTokenUtil.generateToken(userDetails);

            // Récupérer les informations utilisateur
            Utilisateur utilisateur = utilisateurRepository.findByEmail(loginRequest.getEmail())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            // Extraire les rôles
            List<String> roles = userDetails.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());

            // Créer la réponse
            LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo(
                    utilisateur.getId(),
                    utilisateur.getNom(),
                    utilisateur.getEmail(),
                    roles
            );

            LoginResponse response = new LoginResponse(
                    true,
                    "Connexion réussie",
                    token,
                    userInfo
            );

            log.info("✓ Connexion réussie pour: {} (Rôles: {})", loginRequest.getEmail(), roles);
            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            log.error("✗ Identifiants incorrects pour: {}", loginRequest.getEmail());
            return ResponseEntity.status(401).body(new LoginResponse(
                    false,
                    "Email ou mot de passe incorrect",
                    null,
                    null
            ));
        } catch (Exception e) {
            log.error("✗ Erreur lors de la connexion", e);
            return ResponseEntity.status(500).body(new LoginResponse(
                    false,
                    "Erreur serveur: " + e.getMessage(),
                    null,
                    null
            ));
        }
    }

    /**
     * Endpoint de test pour vérifier la validité d'un token
     * GET /api/auth/me
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body("Token manquant ou invalide");
        }

        try {
            String token = authHeader.substring(7);
            String email = jwtTokenUtil.getUsernameFromToken(token);
            
            Utilisateur utilisateur = utilisateurRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            UserDetails userDetails = userDetailsService.loadUserByUsername(email);
            List<String> roles = userDetails.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(new LoginResponse.UserInfo(
                    utilisateur.getId(),
                    utilisateur.getNom(),
                    utilisateur.getEmail(),
                    roles
            ));
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Token invalide");
        }
    }
}
