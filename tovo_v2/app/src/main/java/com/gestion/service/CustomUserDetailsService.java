package com.gestion.service;

import com.gestion.entity.Utilisateur;
import com.gestion.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Utilisateur utilisateur = utilisateurRepository.findByEmailWithRoles(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé: " + email));

        if (!Boolean.TRUE.equals(utilisateur.getEstActif())) {
            throw new UsernameNotFoundException("Compte désactivé: " + email);
        }

        // Récupérer les vrais rôles depuis la base de données
        List<SimpleGrantedAuthority> authorities = utilisateur.getUtilisateurRoles().stream()
                .map(utilisateurRole -> new SimpleGrantedAuthority(utilisateurRole.getRole().getLibelle()))
                .collect(Collectors.toList());

        return new User(
                utilisateur.getEmail(),
                utilisateur.getMotDePasse(),
                authorities
        );
    }
}
