package com.gestion.repository;

import com.gestion.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {
    @Query("SELECT c FROM Client c WHERE c.nom LIKE %:search% OR c.prenom LIKE %:search% OR c.telephone LIKE %:search%")
    List<Client> search(String search);
}
