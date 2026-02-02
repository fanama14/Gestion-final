package com.gestion.service;

import com.gestion.entity.Unite;
import com.gestion.repository.UniteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class UniteService {

    private final UniteRepository uniteRepository;

    public List<Unite> findAll() {
        return uniteRepository.findAll();
    }

    public Optional<Unite> findById(Long id) {
        return uniteRepository.findById(id);
    }

    public Unite save(Unite unite) {
        return uniteRepository.save(unite);
    }

    public void delete(Long id) {
        uniteRepository.deleteById(id);
    }
}
