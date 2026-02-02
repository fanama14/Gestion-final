package com.gestion.service;

import com.gestion.entity.Client;
import com.gestion.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;

    public List<Client> findAll() {
        return clientRepository.findAll();
    }

    public Optional<Client> findById(Long id) {
        return clientRepository.findById(id);
    }

    public List<Client> search(String search) {
        return clientRepository.search(search);
    }

    public Client save(Client client) {
        return clientRepository.save(client);
    }

    public void delete(Long id) {
        clientRepository.deleteById(id);
    }

    public long count() {
        return clientRepository.count();
    }

    public Client findByNomComplet(String nomComplet) {
        return clientRepository.findAll().stream()
                .filter(c -> (c.getNom() + " " + c.getPrenom()).equals(nomComplet))
                .findFirst()
                .orElse(null);
    }
}
