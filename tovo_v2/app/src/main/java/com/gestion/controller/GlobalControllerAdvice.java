package com.gestion.controller;

import com.gestion.service.BonReceptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Controller Advice global pour injecter des attributs dans toutes les vues.
 */
@ControllerAdvice
public class GlobalControllerAdvice {

    @Autowired
    private BonReceptionService bonReceptionService;

    /**
     * Injecte le nombre de contestations en cours dans toutes les vues
     * pour afficher le badge dans le menu.
     */
    @ModelAttribute("contestationsCount")
    public Long contestationsCount() {
        try {
            return bonReceptionService.countContestations();
        } catch (Exception e) {
            // En cas d'erreur, retourner 0 pour ne pas bloquer l'affichage
            return 0L;
        }
    }
}
