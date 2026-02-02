package com.gestion.service;

import com.gestion.dto.kpi.*;
import com.gestion.repository.KpiRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class KpiService {

    private final KpiRepository kpiRepository;

    // ===============================
    // KPI ADMIN / Direction Générale
    // ===============================

    /**
     * Récupère le chiffre d'affaires par mois sur les 12 derniers mois
     */
    public List<ChiffreAffairesDTO> getChiffreAffairesParMois(int mois) {
        LocalDate dateDebut = LocalDate.now().minusMonths(mois);
        List<Object[]> results = kpiRepository.getChiffreAffairesParMois(dateDebut);
        
        return results.stream().map(row -> ChiffreAffairesDTO.builder()
                .mois(convertToLocalDate(row[0]))
                .chiffreAffaires(toBigDecimal(row[1]))
                .build()
        ).collect(Collectors.toList());
    }

    /**
     * Récupère le chiffre d'affaires par client sur les N derniers mois
     */
    public List<ChiffreAffairesDTO> getChiffreAffairesParClient(int mois) {
        LocalDate dateDebut = LocalDate.now().minusMonths(mois);
        List<Object[]> results = kpiRepository.getChiffreAffairesParClient(dateDebut);
        
        return results.stream().map(row -> ChiffreAffairesDTO.builder()
                .clientId(toLong(row[0]))
                .clientNom((String) row[1])
                .chiffreAffaires(toBigDecimal(row[2]))
                .build()
        ).collect(Collectors.toList());
    }

    /**
     * Récupère le CA total pour une période donnée
     */
    public BigDecimal getChiffreAffairesTotal(LocalDate debut, LocalDate fin) {
        BigDecimal ca = kpiRepository.getChiffreAffairesTotal(debut, fin);
        return ca != null ? ca : BigDecimal.ZERO;
    }

    /**
     * Récupère la marge brute par produit
     */
    public List<MargeBruteDTO> getMargesBruteParProduit(int mois) {
        LocalDate dateDebut = LocalDate.now().minusMonths(mois);
        List<Object[]> results = kpiRepository.getMargesBruteParProduit(dateDebut);
        
        return results.stream().map(row -> {
            BigDecimal ca = toBigDecimal(row[2]);
            BigDecimal marge = toBigDecimal(row[4]);
            BigDecimal margePct = ca.compareTo(BigDecimal.ZERO) != 0 
                    ? marge.divide(ca, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                    : BigDecimal.ZERO;
            
            return MargeBruteDTO.builder()
                    .produit((String) row[1])
                    .chiffreAffaires(ca)
                    .coutAchat(toBigDecimal(row[3]))
                    .margeBrute(marge)
                    .margePct(margePct.setScale(2, RoundingMode.HALF_UP))
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * Récupère la marge brute globale
     */
    public MargeBruteDTO getMargeBruteGlobale(int mois) {
        LocalDate dateDebut = LocalDate.now().minusMonths(mois);
        List<Object[]> results = kpiRepository.getMargeBruteGlobale(dateDebut);
        
        // Gestion du cas où le résultat est null ou vide
        if (results == null || results.isEmpty()) {
            return MargeBruteDTO.builder()
                    .chiffreAffaires(BigDecimal.ZERO)
                    .coutAchat(BigDecimal.ZERO)
                    .margeBrute(BigDecimal.ZERO)
                    .margePct(BigDecimal.ZERO)
                    .build();
        }
        
        Object[] row = results.get(0);
        
        // Vérifier qu'on a bien 3 colonnes
        if (row == null || row.length < 3) {
            return MargeBruteDTO.builder()
                    .chiffreAffaires(BigDecimal.ZERO)
                    .coutAchat(BigDecimal.ZERO)
                    .margeBrute(BigDecimal.ZERO)
                    .margePct(BigDecimal.ZERO)
                    .build();
        }
        
        BigDecimal ca = toBigDecimal(row[0]);
        BigDecimal cout = toBigDecimal(row[1]);
        BigDecimal marge = toBigDecimal(row[2]);
        BigDecimal margePct = ca.compareTo(BigDecimal.ZERO) != 0 
                ? marge.divide(ca, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;
        
        return MargeBruteDTO.builder()
                .chiffreAffaires(ca)
                .coutAchat(cout)
                .margeBrute(marge)
                .margePct(margePct.setScale(2, RoundingMode.HALF_UP))
                .build();
    }

    /**
     * Récupère la valeur stock par dépôt
     */
    public List<ValeurStockDTO> getValeurStockParDepot() {
        List<Object[]> results = kpiRepository.getValeurStockParDepot();
        
        return results.stream().map(row -> ValeurStockDTO.builder()
                .depot((String) row[0])
                .valeurStockTotal(toBigDecimal(row[1]))
                .nombreLots(toLong(row[2]))
                .build()
        ).collect(Collectors.toList());
    }

    /**
     * Récupère la valeur stock totale
     */
    public BigDecimal getValeurStockTotale() {
        BigDecimal valeur = kpiRepository.getValeurStockTotale();
        return valeur != null ? valeur : BigDecimal.ZERO;
    }

    /**
     * Récupère la rotation stock par produit
     */
    public List<RotationStockDTO> getRotationStockParProduit(int mois) {
        LocalDate dateDebut = LocalDate.now().minusMonths(mois);
        List<Object[]> results = kpiRepository.getRotationStockParProduit(dateDebut);
        
        return results.stream().map(row -> {
            BigDecimal rotation = toBigDecimal(row[4]);
            String classification;
            if (rotation.compareTo(BigDecimal.valueOf(2)) < 0) {
                classification = "Lent";
            } else if (rotation.compareTo(BigDecimal.valueOf(8)) > 0) {
                classification = "Rapide";
            } else {
                classification = "Normal";
            }
            
            return RotationStockDTO.builder()
                    .produitId(toLong(row[0]))
                    .produit((String) row[1])
                    .cogsAnnuel(toBigDecimal(row[2]))
                    .stockMoyenValeur(toBigDecimal(row[3]))
                    .rotationStock(rotation.setScale(2, RoundingMode.HALF_UP))
                    .classification(classification)
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * Récupère les top surstocks
     */
    public List<SurstockDTO> getTopSurstocks() {
        List<Object[]> results = kpiRepository.getTopSurstocks();
        
        return results.stream().map(row -> {
            BigDecimal moisCouverture = toBigDecimal(row[4]);
            LocalDate dlc = convertToLocalDate(row[6]);
            String risque;
            if (dlc != null && dlc.isBefore(LocalDate.now().plusDays(30))) {
                risque = "DLC_PROCHE";
            } else if (moisCouverture.compareTo(BigDecimal.valueOf(12)) > 0) {
                risque = "OBSOLETE";
            } else {
                risque = "SURSTOCK";
            }
            
            return SurstockDTO.builder()
                    .produitId(toLong(row[0]))
                    .produit((String) row[1])
                    .stockActuel(toInteger(row[2]))
                    .consommationMensuelle(toBigDecimal(row[3]))
                    .moisCouverture(moisCouverture.setScale(1, RoundingMode.HALF_UP))
                    .valeurImmobilisee(toBigDecimal(row[5]))
                    .premiereDlc(dlc)
                    .risque(risque)
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * Récupère les écarts d'inventaire par campagne
     */
    public List<EcartInventaireDTO> getEcartsInventaireParCampagne(int mois) {
        LocalDate dateDebut = LocalDate.now().minusMonths(mois);
        List<Object[]> results = kpiRepository.getEcartsInventaireParCampagne(dateDebut);
        
        return results.stream().map(row -> {
            Long nbComptages = toLong(row[3]);
            Long nbEcarts = toLong(row[4]);
            BigDecimal tauxEcart = nbComptages > 0 
                    ? BigDecimal.valueOf(nbEcarts).divide(BigDecimal.valueOf(nbComptages), 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                    : BigDecimal.ZERO;
            
            return EcartInventaireDTO.builder()
                    .campagneId(toLong(row[0]))
                    .campagne((String) row[1])
                    .dateDebut(convertToLocalDate(row[2]))
                    .nombreComptages(nbComptages)
                    .nombreEcarts(nbEcarts)
                    .ecartTotalQuantite(toInteger(row[5]))
                    .ecartTotalValeur(toBigDecimal(row[6]))
                    .tauxEcartPct(tauxEcart.setScale(2, RoundingMode.HALF_UP))
                    .build();
        }).collect(Collectors.toList());
    }

    // ===============================
    // KPI RESPONSABLE_ACHAT
    // ===============================

    /**
     * Cycle time DA -> BC
     */
    public List<CycleTimeAchatDTO> getCycleTimeAchat(int mois) {
        LocalDate dateDebut = LocalDate.now().minusMonths(mois);
        List<Object[]> results = kpiRepository.getCycleTimeAchat(dateDebut);
        
        return results.stream().map(row -> CycleTimeAchatDTO.builder()
                .mois(convertToLocalDate(row[0]))
                .moyenneJours(toBigDecimal(row[1]))
                .nombreCommandes(toLong(row[2]))
                .build()
        ).collect(Collectors.toList());
    }

    /**
     * OTD par fournisseur
     */
    public List<OTDFournisseurDTO> getOTDParFournisseur(int mois) {
        LocalDate dateDebut = LocalDate.now().minusMonths(mois);
        List<Object[]> results = kpiRepository.getOTDParFournisseur(dateDebut);
        
        return results.stream().map(row -> {
            Long total = toLong(row[2]);
            Long aTemps = toLong(row[3]);
            BigDecimal otdPct = total > 0 
                    ? BigDecimal.valueOf(aTemps).divide(BigDecimal.valueOf(total), 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                    : BigDecimal.ZERO;
            
            return OTDFournisseurDTO.builder()
                    .fournisseurId(toLong(row[0]))
                    .fournisseur((String) row[1])
                    .totalCommandes(total)
                    .livraisonsATemps(aTemps)
                    .otdPct(otdPct.setScale(2, RoundingMode.HALF_UP))
                    .delaiMoyenJours(toBigDecimal(row[4]))
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * Taux de conformité par fournisseur
     */
    public List<TauxConformiteDTO> getTauxConformiteParFournisseur(int mois) {
        LocalDate dateDebut = LocalDate.now().minusMonths(mois);
        List<Object[]> results = kpiRepository.getTauxConformiteParFournisseur(dateDebut);
        
        return results.stream().map(row -> {
            Long total = toLong(row[2]);
            Long conformes = toLong(row[3]);
            BigDecimal tauxPct = total > 0 
                    ? BigDecimal.valueOf(conformes).divide(BigDecimal.valueOf(total), 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                    : BigDecimal.ZERO;
            
            return TauxConformiteDTO.builder()
                    .fournisseurId(toLong(row[0]))
                    .fournisseur((String) row[1])
                    .totalReceptions(total)
                    .receptionsConformes(conformes)
                    .tauxConformitePct(tauxPct.setScale(2, RoundingMode.HALF_UP))
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * Litiges factures
     */
    public List<LitigeFactureDTO> getLitigesFacturesParMois(int mois) {
        LocalDate dateDebut = LocalDate.now().minusMonths(mois);
        List<Object[]> results = kpiRepository.getLitigesFacturesParMois(dateDebut);
        
        return results.stream().map(row -> {
            Long total = toLong(row[1]);
            Long litiges = toLong(row[2]);
            BigDecimal tauxPct = total > 0 
                    ? BigDecimal.valueOf(litiges).divide(BigDecimal.valueOf(total), 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                    : BigDecimal.ZERO;
            
            return LitigeFactureDTO.builder()
                    .mois(convertToLocalDate(row[0]))
                    .totalFactures(total)
                    .facturesAvecLitige(litiges)
                    .tauxLitigePct(tauxPct.setScale(2, RoundingMode.HALF_UP))
                    .valeurEcarts(toBigDecimal(row[3]))
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * Concentration fournisseurs
     */
    public List<ConcentrationFournisseurDTO> getConcentrationFournisseurs(int mois) {
        LocalDate dateDebut = LocalDate.now().minusMonths(mois);
        List<Object[]> results = kpiRepository.getConcentrationFournisseurs(dateDebut);
        
        BigDecimal cumul = BigDecimal.ZERO;
        List<ConcentrationFournisseurDTO> dtos = new ArrayList<>();
        
        for (Object[] row : results) {
            BigDecimal part = toBigDecimal(row[4]);
            cumul = cumul.add(part);
            
            String alerte;
            if (part.compareTo(BigDecimal.valueOf(30)) > 0) {
                alerte = "ÉLEVÉ";
            } else if (part.compareTo(BigDecimal.valueOf(15)) > 0) {
                alerte = "MODÉRÉ";
            } else {
                alerte = "FAIBLE";
            }
            
            dtos.add(ConcentrationFournisseurDTO.builder()
                    .fournisseurId(toLong(row[0]))
                    .fournisseur((String) row[1])
                    .montantTotal(toBigDecimal(row[2]))
                    .nombreCommandes(toLong(row[3]))
                    .partAchatPct(part.setScale(2, RoundingMode.HALF_UP))
                    .cumulPct(cumul.setScale(2, RoundingMode.HALF_UP))
                    .alerteRisque(alerte)
                    .build());
        }
        
        return dtos;
    }

    /**
     * Évolution prix articles
     */
    public List<EvolutionPrixDTO> getEvolutionPrixArticles(int mois) {
        LocalDate dateDebut = LocalDate.now().minusMonths(mois);
        List<Object[]> results = kpiRepository.getEvolutionPrixArticles(dateDebut);
        
        return results.stream().map(row -> EvolutionPrixDTO.builder()
                .articleId(toLong(row[0]))
                .article((String) row[1])
                .fournisseurId(toLong(row[2]))
                .fournisseur((String) row[3])
                .dateCreation(convertToLocalDate(row[4]))
                .prixUnitaire(toBigDecimal(row[5]))
                .build()
        ).collect(Collectors.toList());
    }

    // ===============================
    // KPI RESPONSABLE_STOCK
    // ===============================

    /**
     * Précision stock dernière campagne
     */
    public List<PrecisionStockDTO> getPrecisionStockDerniereCampagne() {
        List<Object[]> results = kpiRepository.getPrecisionStockDerniereCampagne();
        
        return results.stream().map(row -> {
            Integer systeme = toInteger(row[2]);
            Integer reel = toInteger(row[3]);
            Integer ecart = toInteger(row[4]);
            BigDecimal ecartPct = systeme != null && systeme > 0 
                    ? BigDecimal.valueOf(ecart).divide(BigDecimal.valueOf(systeme), 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                    : BigDecimal.ZERO;
            
            String niveau;
            if (ecartPct.compareTo(BigDecimal.valueOf(2)) < 0) {
                niveau = "PRÉCIS";
            } else if (ecartPct.compareTo(BigDecimal.valueOf(5)) < 0) {
                niveau = "ACCEPTABLE";
            } else {
                niveau = "IMPRÉCIS";
            }
            
            return PrecisionStockDTO.builder()
                    .produitId(toLong(row[0]))
                    .produit((String) row[1])
                    .quantiteSysteme(systeme)
                    .quantiteReelle(reel)
                    .ecart(ecart)
                    .ecartPct(ecartPct.setScale(2, RoundingMode.HALF_UP))
                    .niveauPrecision(niveau)
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * Stocks obsolescence / risque péremption
     */
    public List<ObsolescenceDTO> getStocksObsolescenceRisque() {
        List<Object[]> results = kpiRepository.getStocksObsolescenceRisque();
        
        return results.stream().map(row -> {
            LocalDate dlc = convertToLocalDate(row[5]);
            Long joursSansMvt = toLong(row[6]);
            
            String statut;
            if (dlc != null && dlc.isBefore(LocalDate.now().plusDays(30))) {
                statut = "DLC_PROCHE";
            } else if (joursSansMvt != null && joursSansMvt > 180) {
                statut = "OBSOLÈTE";
            } else if (joursSansMvt != null && joursSansMvt > 90) {
                statut = "DORMANT";
            } else {
                statut = "RISQUE";
            }
            
            return ObsolescenceDTO.builder()
                    .stockId(toLong(row[0]))
                    .produitId(toLong(row[1]))
                    .produit((String) row[2])
                    .codeLot((String) row[3])
                    .stockActuel(toInteger(row[4]))
                    .dateDlc(dlc)
                    .joursSansMouvement(joursSansMvt)
                    .valeurRisque(toBigDecimal(row[7]))
                    .statutRisque(statut)
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * Productivité par magasinier
     */
    public List<ProductiviteDTO> getProductiviteParMagasinier(int jours) {
        LocalDate dateDebut = LocalDate.now().minusDays(jours);
        List<Object[]> results = kpiRepository.getProductiviteParMagasinier(dateDebut);
        
        return results.stream().map(row -> {
            Long lignes = toLong(row[3]);
            BigDecimal lignesParHeure = BigDecimal.valueOf(lignes).divide(BigDecimal.valueOf(8), 2, RoundingMode.HALF_UP);
            
            return ProductiviteDTO.builder()
                    .utilisateurId(toLong(row[0]))
                    .magasinier((String) row[1])
                    .jour(convertToLocalDate(row[2]))
                    .lignesPreparees(lignes)
                    .lignesParHeure(lignesParHeure)
                    .build();
        }).collect(Collectors.toList());
    }

    // ===============================
    // KPI RESPONSABLE_VENTES
    // ===============================

    /**
     * Statut commandes clients
     */
    public List<StatutCommandeDTO> getStatutCommandesClients(int mois) {
        LocalDate dateDebut = LocalDate.now().minusMonths(mois);
        List<Object[]> results = kpiRepository.getStatutCommandesClients(dateDebut);
        
        return results.stream().map(row -> StatutCommandeDTO.builder()
                .statutCommande((String) row[0])
                .nombreCommandes(toLong(row[1]))
                .valeurCommandes(toBigDecimal(row[2]))
                .build()
        ).collect(Collectors.toList());
    }

    /**
     * Taux d'annulation par mois
     */
    public List<TauxAnnulationDTO> getTauxAnnulationParMois(int mois) {
        LocalDate dateDebut = LocalDate.now().minusMonths(mois);
        List<Object[]> results = kpiRepository.getTauxAnnulationParMois(dateDebut);
        
        return results.stream().map(row -> {
            Long total = toLong(row[1]);
            Long annulees = toLong(row[2]);
            BigDecimal tauxPct = total > 0 
                    ? BigDecimal.valueOf(annulees).divide(BigDecimal.valueOf(total), 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                    : BigDecimal.ZERO;
            
            return TauxAnnulationDTO.builder()
                    .mois(convertToLocalDate(row[0]))
                    .totalCommandes(total)
                    .commandesAnnulees(annulees)
                    .tauxAnnulationPct(tauxPct.setScale(2, RoundingMode.HALF_UP))
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * Remises accordées
     */
    public List<RemiseDTO> getRemisesAccordees(int mois) {
        LocalDate dateDebut = LocalDate.now().minusMonths(mois);
        List<Object[]> results = kpiRepository.getRemisesAccordees(dateDebut);
        
        return results.stream().map(row -> {
            BigDecimal remisePct = toBigDecimal(row[8]);
            String niveau;
            if (remisePct.compareTo(BigDecimal.valueOf(20)) > 0) {
                niveau = "EXCEPTION";
            } else if (remisePct.compareTo(BigDecimal.valueOf(10)) > 0) {
                niveau = "ALERTE";
            } else {
                niveau = "OK";
            }
            
            return RemiseDTO.builder()
                    .utilisateurId(toLong(row[0]))
                    .commercial((String) row[1])
                    .clientId(toLong(row[2]))
                    .client((String) row[3])
                    .produitId(toLong(row[4]))
                    .produit((String) row[5])
                    .prixCatalogue(toBigDecimal(row[6]))
                    .prixFacture(toBigDecimal(row[7]))
                    .remisePct(remisePct.setScale(2, RoundingMode.HALF_UP))
                    .niveauRemise(niveau)
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * Backlog non servi
     */
    public List<BacklogDTO> getBacklogNonServi(int mois) {
        LocalDate dateDebut = LocalDate.now().minusMonths(mois);
        List<Object[]> results = kpiRepository.getBacklogNonServi(dateDebut);
        
        return results.stream().map(row -> {
            Integer demande = toInteger(row[3]);
            Integer dispo = toInteger(row[4]);
            Integer manque = demande - dispo;
            
            return BacklogDTO.builder()
                    .produitId(toLong(row[0]))
                    .produit((String) row[1])
                    .commandesEnAttente(toLong(row[2]))
                    .quantiteDemandee(demande)
                    .stockDisponible(dispo)
                    .manque(manque > 0 ? manque : 0)
                    .caPerdu(toBigDecimal(row[5]))
                    .build();
        }).collect(Collectors.toList());
    }

    // ===============================
    // KPI RESPONSABLE_INVENTAIRE
    // ===============================

    /**
     * Avancement campagnes
     */
    public List<CampagneAvancementDTO> getAvancementCampagnes(int mois) {
        LocalDate dateDebut = LocalDate.now().minusMonths(mois);
        List<Object[]> results = kpiRepository.getAvancementCampagnes(dateDebut);
        
        return results.stream().map(row -> {
            Long depots = toLong(row[5]);
            Long realises = toLong(row[6]);
            BigDecimal taux = (depots != null && depots > 0)
                ? BigDecimal.valueOf(realises != null ? realises : 0L)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(depots), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

            return CampagneAvancementDTO.builder()
                .campagneId(toLong(row[0]))
                .campagne((String) row[1])
                .statut((String) row[2])
                .dateDebut(convertToLocalDate(row[3]))
                .dateFin(convertToLocalDate(row[4]))
                .depotsCibles(depots)
                .comptagesRealises(realises)
                .tauxCompletionPct(taux)
                .build();
        }).collect(Collectors.toList());
    }

    /**
     * Écarts par statut
     */
    public List<StatutEcartDTO> getEcartsParStatut(int mois) {
        LocalDate dateDebut = LocalDate.now().minusMonths(mois);
        List<Object[]> results = kpiRepository.getEcartsParStatut(dateDebut);
        
        return results.stream().map(row -> StatutEcartDTO.builder()
                .statutEcart((String) row[0])
                .nombreEcarts(toLong(row[1]))
                .ecartTotalQuantite(toInteger(row[2]))
                .ecartTotalValeur(toBigDecimal(row[3]))
                .ajustementsProposés(toLong(row[4]))
                .ajustementsApprouves(toLong(row[5]))
                .build()
        ).collect(Collectors.toList());
    }

    // ===============================
    // KPI RESPONSABLE_KPI / Finance
    // ===============================

    /**
     * Variation marge par mois
     */
    public List<VariationMargeDTO> getVariationMargeParMois(int mois) {
        LocalDate dateDebut = LocalDate.now().minusMonths(mois);
        List<Object[]> results = kpiRepository.getVariationMargeParMois(dateDebut);
        
        List<VariationMargeDTO> dtos = new ArrayList<>();
        BigDecimal margePctPrecedent = null;
        
        // Parcourir en ordre inverse pour calculer la variation
        for (int i = results.size() - 1; i >= 0; i--) {
            Object[] row = results.get(i);
            BigDecimal ca = toBigDecimal(row[1]);
            BigDecimal marge = toBigDecimal(row[3]);
            BigDecimal margePct = ca.compareTo(BigDecimal.ZERO) != 0 
                    ? marge.divide(ca, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                    : BigDecimal.ZERO;
            
            BigDecimal variation = margePctPrecedent != null 
                    ? margePct.subtract(margePctPrecedent)
                    : BigDecimal.ZERO;
            
            dtos.add(0, VariationMargeDTO.builder()
                    .mois(convertToLocalDate(row[0]))
                    .chiffreAffaires(ca)
                    .cout(toBigDecimal(row[2]))
                    .margeBrute(marge)
                    .margePct(margePct.setScale(2, RoundingMode.HALF_UP))
                    .margePctPrecedent(margePctPrecedent)
                    .variationMargePct(variation.setScale(2, RoundingMode.HALF_UP))
                    .build());
            
            margePctPrecedent = margePct;
        }
        
        return dtos;
    }

    // ===============================
    // Dashboard Summary
    // ===============================

    /**
     * Récupère un résumé global des KPIs pour le dashboard
     */
    public DashboardSummaryDTO getDashboardSummary() {
        LocalDate now = LocalDate.now();
        LocalDate debutMois = now.withDayOfMonth(1);
        LocalDate debutMoisPrecedent = debutMois.minusMonths(1);
        LocalDate finMoisPrecedent = debutMois.minusDays(1);
        
        // CA
        BigDecimal caMois = getChiffreAffairesTotal(debutMois, now);
        BigDecimal caMoisPrecedent = getChiffreAffairesTotal(debutMoisPrecedent, finMoisPrecedent);
        BigDecimal evolutionCa = caMoisPrecedent.compareTo(BigDecimal.ZERO) != 0
                ? caMois.subtract(caMoisPrecedent).divide(caMoisPrecedent, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;
        
        // Marge
        MargeBruteDTO margeGlobale = getMargeBruteGlobale(1);
        
        // Stock
        BigDecimal valeurStock = getValeurStockTotale();
        
        // Compteurs
        Long demandesEnCours = kpiRepository.countDemandesAchatEnCours();
        Long commandesFournisseurs = kpiRepository.countCommandesFournisseursEnCours();
        Long commandesClientEnCours = kpiRepository.countCommandesClientEnCours();
        Long commandesClientLivrees = kpiRepository.countCommandesClientLivrees();
        Long campagnesOuvertes = kpiRepository.countCampagnesOuvertes();
        Long ecartsNonResolus = kpiRepository.countEcartsNonResolus();
        Long ajustementsEnAttente = kpiRepository.countAjustementsEnAttente();
        
        // Factures bloquées
        List<Object[]> facturesResults = kpiRepository.countFacturesBloquees();
        Long facturesBloquees = 0L;
        BigDecimal valeurBloquees = BigDecimal.ZERO;
        if (facturesResults != null && !facturesResults.isEmpty() && facturesResults.get(0) != null) {
            Object[] result = facturesResults.get(0);
            facturesBloquees = toLong(result[0]);
            if (result.length > 1) {
                valeurBloquees = toBigDecimal(result[1]);
            }
        }
        
        // Obsolescence
        List<ObsolescenceDTO> obsolescence = getStocksObsolescenceRisque();
        long produitsDlcProche = obsolescence.stream().filter(o -> "DLC_PROCHE".equals(o.getStatutRisque())).count();
        long produitsObsoletes = obsolescence.stream().filter(o -> "OBSOLÈTE".equals(o.getStatutRisque())).count();
        BigDecimal valeurRisque = obsolescence.stream()
                .map(ObsolescenceDTO::getValeurRisque)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return DashboardSummaryDTO.builder()
                .chiffreAffairesTotal(caMois)
                .chiffreAffairesMoisPrecedent(caMoisPrecedent)
                .evolutionCaPct(evolutionCa.setScale(2, RoundingMode.HALF_UP))
                .margeBruteGlobale(margeGlobale.getMargeBrute())
                .margePctGlobale(margeGlobale.getMargePct())
                .valeurStockTotale(valeurStock)
                .demandesAchatEnCours(demandesEnCours != null ? demandesEnCours : 0L)
                .commandesFournisseursEnCours(commandesFournisseurs != null ? commandesFournisseurs : 0L)
                .commandesClientEnCours(commandesClientEnCours != null ? commandesClientEnCours : 0L)
                .commandesClientLivrees(commandesClientLivrees != null ? commandesClientLivrees : 0L)
                .produitsDlcProche(produitsDlcProche)
                .produitsObsoletes(produitsObsoletes)
                .valeurRisqueObsolescence(valeurRisque)
                .campagnesOuvertes(campagnesOuvertes != null ? campagnesOuvertes : 0L)
                .ecartsNonResolus(ecartsNonResolus != null ? ecartsNonResolus : 0L)
                .ajustementsEnAttente(ajustementsEnAttente != null ? ajustementsEnAttente : 0L)
                .facturesBloquees(facturesBloquees != null ? facturesBloquees : 0L)
                .valeurFacturesBloquees(valeurBloquees)
                .build();
    }

    // ===============================
    // Utilitaires de conversion
    // ===============================

    private LocalDate convertToLocalDate(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Date) {
            return ((Date) obj).toLocalDate();
        }
        if (obj instanceof Timestamp) {
            return ((Timestamp) obj).toLocalDateTime().toLocalDate();
        }
        if (obj instanceof LocalDate) {
            return (LocalDate) obj;
        }
        // Support additional temporal types that may be returned by JDBC/Hibernate
        if (obj instanceof java.time.LocalDateTime) {
            return ((java.time.LocalDateTime) obj).toLocalDate();
        }
        if (obj instanceof java.time.OffsetDateTime) {
            return ((java.time.OffsetDateTime) obj).toLocalDate();
        }
        if (obj instanceof java.time.ZonedDateTime) {
            return ((java.time.ZonedDateTime) obj).toLocalDate();
        }
        if (obj instanceof java.time.Instant) {
            return java.time.Instant.class.cast(obj).atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        }
        return null;
    }

    private BigDecimal toBigDecimal(Object obj) {
        if (obj == null) return BigDecimal.ZERO;
        if (obj instanceof BigDecimal) return (BigDecimal) obj;
        if (obj instanceof Number) return BigDecimal.valueOf(((Number) obj).doubleValue());
        return BigDecimal.ZERO;
    }

    private Long toLong(Object obj) {
        if (obj == null) return 0L;
        if (obj instanceof Number) return ((Number) obj).longValue();
        return 0L;
    }

    private Integer toInteger(Object obj) {
        if (obj == null) return 0;
        if (obj instanceof Number) return ((Number) obj).intValue();
        return 0;
    }
}
