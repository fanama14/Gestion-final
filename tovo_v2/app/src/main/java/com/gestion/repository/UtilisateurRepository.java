package com.gestion.repository;

import com.gestion.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByEmail(String email);
    boolean existsByEmail(String email);

    @Query("SELECT u FROM Utilisateur u LEFT JOIN FETCH u.utilisateurRoles ur LEFT JOIN FETCH ur.role WHERE u.email = :email")
    Optional<Utilisateur> findByEmailWithRoles(@Param("email") String email);
}
