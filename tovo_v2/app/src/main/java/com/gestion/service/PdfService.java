package com.gestion.service;

import com.gestion.entity.BonCommande;
import com.gestion.entity.DemandeAchatLigne;
import com.gestion.entity.FactureFournisseur;
import com.gestion.entity.FournisseurArticlePrix;
import com.gestion.repository.FournisseurArticlePrixRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Text;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.layout.borders.SolidBorder;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;
import com.gestion.entity.FactureProforma;
import com.gestion.entity.FactureProformaFille;

@Service
@RequiredArgsConstructor
public class PdfService {

    private final FournisseurArticlePrixRepository prixRepository;

    public ByteArrayInputStream generateBonCommandePdf(BonCommande commande) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc, PageSize.A4);
            document.setMargins(40, 40, 40, 40);

            PdfFont boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            PdfFont normalFont = PdfFontFactory.createFont(StandardFonts.HELVETICA);
            
            DeviceRgb primaryColor = new DeviceRgb(41, 128, 185); // Bleu professionnel
            DeviceRgb accentColor = new DeviceRgb(52, 152, 219);  // Bleu clair
            DeviceRgb lightGray = new DeviceRgb(245, 245, 245);   // Gris clair pour alternance
            DeviceRgb white = new DeviceRgb(255, 255, 255);       // Blanc

            // En-tête avec nom de la société
            Table headerTable = new Table(UnitValue.createPercentArray(new float[]{50, 50})).useAllAvailableWidth();
            headerTable.setBorder(null);
            
            Cell logoCell = new Cell().add(
                new Paragraph("PRESTIGE")
                    .setFont(boldFont)
                    .setFontSize(24)
                    .setFontColor(primaryColor)
                    .setBold()
            ).setBorder(null).setVerticalAlignment(VerticalAlignment.MIDDLE);
            headerTable.addCell(logoCell);
            
            Cell infoCell = new Cell().add(
                new Paragraph("Gestion d'achats et stocks")
                    .setFont(normalFont)
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.RIGHT)
            ).setBorder(null).setVerticalAlignment(VerticalAlignment.MIDDLE);
            headerTable.addCell(infoCell);
            
            document.add(headerTable);
            
            // Ligne de séparation
            document.add(new Paragraph("\n").setMarginTop(-10));
            Table separator = new Table(1).useAllAvailableWidth();
            separator.setBorder(new SolidBorder(primaryColor, 2));
            separator.addCell(new Cell().add(new Paragraph("")).setBorder(null).setHeight(2).setBackgroundColor(primaryColor));
            document.add(separator);

            document.add(new Paragraph("\n"));

            // Titre du document
            Paragraph title = new Paragraph("BON DE COMMANDE N° " + commande.getId())
                .setFont(boldFont)
                .setFontSize(18)
                .setFontColor(primaryColor)
                .setTextAlignment(TextAlignment.CENTER);
            document.add(title);

            document.add(new Paragraph("\n"));

            // Informations générales
            Table info = new Table(UnitValue.createPercentArray(new float[]{30, 70})).useAllAvailableWidth();
            info.addCell(new Cell().add(new Paragraph("Fournisseur:").setFont(boldFont).setFontSize(10)).setBackgroundColor(lightGray).setBorder(null).setPadding(8));
            info.addCell(new Cell().add(new Paragraph(commande.getFournisseur() != null ? commande.getFournisseur().getLibelle() : "").setFont(normalFont).setFontSize(10)).setBorder(null).setPadding(8));
            info.addCell(new Cell().add(new Paragraph("Date:").setFont(boldFont).setFontSize(10)).setBackgroundColor(lightGray).setBorder(null).setPadding(8));
            info.addCell(new Cell().add(new Paragraph(commande.getDateCreation() != null ? commande.getDateCreation().toString() : "").setFont(normalFont).setFontSize(10)).setBorder(null).setPadding(8));
            info.addCell(new Cell().add(new Paragraph("Montant total:").setFont(boldFont).setFontSize(10)).setBackgroundColor(lightGray).setBorder(null).setPadding(8));
            info.addCell(new Cell().add(new Paragraph(commande.getMontant() != null ? commande.getMontant().toString() + " Ar" : "").setFont(boldFont).setFontSize(11).setFontColor(primaryColor)).setBorder(null).setPadding(8));
            document.add(info);

            document.add(new Paragraph("\n"));
            
            // Titre section articles
            Paragraph articlesTitle = new Paragraph("Détail des articles")
                .setFont(boldFont)
                .setFontSize(12)
                .setFontColor(primaryColor);
            document.add(articlesTitle);
            document.add(new Paragraph("\n").setMarginTop(-5));

            // Tableau des articles avec en-tête coloré
            Table table = new Table(UnitValue.createPercentArray(new float[]{40, 15, 20, 25})).useAllAvailableWidth();
            
            // En-têtes avec couleur
            table.addHeaderCell(new Cell().add(new Paragraph("Article").setFont(boldFont).setFontSize(10).setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(primaryColor).setPadding(8).setTextAlignment(TextAlignment.LEFT));
            table.addHeaderCell(new Cell().add(new Paragraph("Quantité").setFont(boldFont).setFontSize(10).setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(primaryColor).setPadding(8).setTextAlignment(TextAlignment.CENTER));
            table.addHeaderCell(new Cell().add(new Paragraph("Prix unitaire").setFont(boldFont).setFontSize(10).setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(primaryColor).setPadding(8).setTextAlignment(TextAlignment.RIGHT));
            table.addHeaderCell(new Cell().add(new Paragraph("Montant").setFont(boldFont).setFontSize(10).setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(primaryColor).setPadding(8).setTextAlignment(TextAlignment.RIGHT));

            // Lignes avec alternance de couleurs
            if (commande.getDemandeAchat() != null && commande.getDemandeAchat().getLignes() != null) {
                int rowIndex = 0;
                for (DemandeAchatLigne ligne : commande.getDemandeAchat().getLignes()) {
                    DeviceRgb bgColor = (rowIndex % 2 == 0) ? white : lightGray;
                    
                    table.addCell(new Cell().add(new Paragraph(ligne.getArticle().getLibelle()).setFont(normalFont).setFontSize(9))
                        .setBackgroundColor(bgColor).setPadding(6));
                    table.addCell(new Cell().add(new Paragraph(String.valueOf(ligne.getQuantite())).setFont(normalFont).setFontSize(9))
                        .setBackgroundColor(bgColor).setPadding(6).setTextAlignment(TextAlignment.CENTER));

                    BigDecimal prixUnitaire = BigDecimal.ZERO;
                    if (commande.getFournisseur() != null) {
                        List<FournisseurArticlePrix> prixList = prixRepository.findPrixActifs(ligne.getArticle().getId(), commande.getFournisseur().getId());
                        if (!prixList.isEmpty()) {
                            prixUnitaire = prixList.get(0).getMontant();
                        }
                    }

                    table.addCell(new Cell().add(new Paragraph(String.format("%.2f Ar", prixUnitaire)).setFont(normalFont).setFontSize(9))
                        .setBackgroundColor(bgColor).setPadding(6).setTextAlignment(TextAlignment.RIGHT));
                    BigDecimal montantLigne = prixUnitaire.multiply(new BigDecimal(ligne.getQuantite() == null ? 0 : ligne.getQuantite()));
                    table.addCell(new Cell().add(new Paragraph(String.format("%.2f Ar", montantLigne)).setFont(normalFont).setFontSize(9))
                        .setBackgroundColor(bgColor).setPadding(6).setTextAlignment(TextAlignment.RIGHT));
                    
                    rowIndex++;
                }
            }

            document.add(table);
            
            // Pied de page
            document.add(new Paragraph("\n\n"));
            Paragraph footer = new Paragraph("Merci pour votre confiance - PRESTIGE")
                .setFont(normalFont)
                .setFontSize(9)
                .setFontColor(new DeviceRgb(128, 128, 128))
                .setTextAlignment(TextAlignment.CENTER);
            document.add(footer);

            document.close();
        } catch (IOException ex) {
            throw new RuntimeException("Erreur génération PDF: " + ex.getMessage(), ex);
        }

        return new ByteArrayInputStream(out.toByteArray());
    }

    @Transactional(readOnly = true)
    public ByteArrayInputStream generateDevisPdf(FactureProforma devis) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc, PageSize.A4);
            document.setMargins(40, 40, 40, 40);

            PdfFont boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            PdfFont normalFont = PdfFontFactory.createFont(StandardFonts.HELVETICA);
            
            DeviceRgb primaryColor = new DeviceRgb(41, 128, 185);
            DeviceRgb accentColor = new DeviceRgb(52, 152, 219);
            DeviceRgb lightGray = new DeviceRgb(245, 245, 245);
            DeviceRgb white = new DeviceRgb(255, 255, 255);

            // En-tête avec nom de la société
            Table headerTable = new Table(UnitValue.createPercentArray(new float[]{50, 50})).useAllAvailableWidth();
            headerTable.setBorder(null);
            
            Cell logoCell = new Cell().add(
                new Paragraph("PRESTIGE")
                    .setFont(boldFont)
                    .setFontSize(24)
                    .setFontColor(primaryColor)
                    .setBold()
            ).setBorder(null).setVerticalAlignment(VerticalAlignment.MIDDLE);
            headerTable.addCell(logoCell);
            
            Cell infoCell = new Cell().add(
                new Paragraph("Gestion d'achats et stocks")
                    .setFont(normalFont)
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.RIGHT)
            ).setBorder(null).setVerticalAlignment(VerticalAlignment.MIDDLE);
            headerTable.addCell(infoCell);
            
            document.add(headerTable);
            
            // Ligne de séparation
            document.add(new Paragraph("\n").setMarginTop(-10));
            Table separator = new Table(1).useAllAvailableWidth();
            separator.setBorder(new SolidBorder(primaryColor, 2));
            separator.addCell(new Cell().add(new Paragraph("")).setBorder(null).setHeight(2).setBackgroundColor(primaryColor));
            document.add(separator);

            document.add(new Paragraph("\n"));

            // Titre du document
            Paragraph title = new Paragraph("DEVIS " + (devis.getId() != null ? "N° " + devis.getId() : ""))
                    .setFont(boldFont)
                    .setFontSize(18)
                    .setFontColor(primaryColor)
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(title);

            document.add(new Paragraph("\n"));

            // Section Informations Client
            Paragraph clientTitle = new Paragraph("Informations Client")
                    .setFont(boldFont)
                    .setFontSize(12)
                    .setFontColor(primaryColor);
            document.add(clientTitle);
            document.add(new Paragraph("\n").setMarginTop(-5));

            Table clientInfo = new Table(UnitValue.createPercentArray(new float[]{30, 70})).useAllAvailableWidth();
            clientInfo.addCell(new Cell().add(new Paragraph("Nom:").setFont(boldFont).setFontSize(10)).setBackgroundColor(lightGray).setBorder(null).setPadding(8));
            clientInfo.addCell(new Cell().add(new Paragraph(devis.getClient() != null ? devis.getClient().getNomComplet() : devis.getNomClient()).setFont(normalFont).setFontSize(10)).setBorder(null).setPadding(8));
            if (devis.getClient() != null && devis.getClient().getTelephone() != null) {
                clientInfo.addCell(new Cell().add(new Paragraph("Téléphone:").setFont(boldFont).setFontSize(10)).setBackgroundColor(lightGray).setBorder(null).setPadding(8));
                clientInfo.addCell(new Cell().add(new Paragraph(devis.getClient().getTelephone()).setFont(normalFont).setFontSize(10)).setBorder(null).setPadding(8));
            }
            document.add(clientInfo);

            document.add(new Paragraph("\n"));

            // Section Informations Devis
            Paragraph devisTitle = new Paragraph("Informations Devis")
                    .setFont(boldFont)
                    .setFontSize(12)
                    .setFontColor(primaryColor);
            document.add(devisTitle);
            document.add(new Paragraph("\n").setMarginTop(-5));

            Table devisInfo = new Table(UnitValue.createPercentArray(new float[]{30, 70})).useAllAvailableWidth();
            devisInfo.addCell(new Cell().add(new Paragraph("Date de création:").setFont(boldFont).setFontSize(10)).setBackgroundColor(lightGray).setBorder(null).setPadding(8));
            devisInfo.addCell(new Cell().add(new Paragraph(devis.getDateCreation() != null ? devis.getDateCreation().toString() : "").setFont(normalFont).setFontSize(10)).setBorder(null).setPadding(8));
            if (devis.getDateEcheance() != null) {
                devisInfo.addCell(new Cell().add(new Paragraph("Date d'échéance:").setFont(boldFont).setFontSize(10)).setBackgroundColor(lightGray).setBorder(null).setPadding(8));
                devisInfo.addCell(new Cell().add(new Paragraph(devis.getDateEcheance().toString()).setFont(normalFont).setFontSize(10)).setBorder(null).setPadding(8));
            }
            devisInfo.addCell(new Cell().add(new Paragraph("Statut:").setFont(boldFont).setFontSize(10)).setBackgroundColor(lightGray).setBorder(null).setPadding(8));
            devisInfo.addCell(new Cell().add(new Paragraph(devis.getStatut() != null ? devis.getStatut().name() : "").setFont(normalFont).setFontSize(10)).setBorder(null).setPadding(8));
            if (devis.getUtilisateur() != null) {
                devisInfo.addCell(new Cell().add(new Paragraph("Créé par:").setFont(boldFont).setFontSize(10)).setBackgroundColor(lightGray).setBorder(null).setPadding(8));
                devisInfo.addCell(new Cell().add(new Paragraph(devis.getUtilisateur().getNom() + " (" + devis.getUtilisateur().getEmail() + ")").setFont(normalFont).setFontSize(10)).setBorder(null).setPadding(8));
            }
            document.add(devisInfo);

            document.add(new Paragraph("\n"));

            // Section Détail des Produits
            Paragraph produitsTitle = new Paragraph("Détail des Produits")
                    .setFont(boldFont)
                    .setFontSize(12)
                    .setFontColor(primaryColor);
            document.add(produitsTitle);
            document.add(new Paragraph("\n").setMarginTop(-5));

            Table table = new Table(UnitValue.createPercentArray(new float[]{40, 15, 20, 25})).useAllAvailableWidth();
            table.addHeaderCell(new Cell().add(new Paragraph("Produit").setFont(boldFont).setFontSize(10).setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(primaryColor).setPadding(8).setTextAlignment(TextAlignment.LEFT));
            table.addHeaderCell(new Cell().add(new Paragraph("Quantité").setFont(boldFont).setFontSize(10).setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(primaryColor).setPadding(8).setTextAlignment(TextAlignment.CENTER));
            table.addHeaderCell(new Cell().add(new Paragraph("Prix unitaire").setFont(boldFont).setFontSize(10).setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(primaryColor).setPadding(8).setTextAlignment(TextAlignment.RIGHT));
            table.addHeaderCell(new Cell().add(new Paragraph("Montant").setFont(boldFont).setFontSize(10).setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(primaryColor).setPadding(8).setTextAlignment(TextAlignment.RIGHT));

            if (devis.getLignes() != null) {
                int rowIndex = 0;
                for (FactureProformaFille ligne : devis.getLignes()) {
                    DeviceRgb bgColor = (rowIndex % 2 == 0) ? white : lightGray;
                    
                    table.addCell(new Cell().add(new Paragraph(ligne.getProduit() != null ? ligne.getProduit().getLibelle() : "").setFont(normalFont).setFontSize(9))
                        .setBackgroundColor(bgColor).setPadding(6));
                    table.addCell(new Cell().add(new Paragraph(String.valueOf(ligne.getQuantite() == null ? 0 : ligne.getQuantite())).setFont(normalFont).setFontSize(9))
                        .setBackgroundColor(bgColor).setPadding(6).setTextAlignment(TextAlignment.CENTER));
                    BigDecimal pu = ligne.getPrixUnitaire() != null ? ligne.getPrixUnitaire() : BigDecimal.ZERO;
                    table.addCell(new Cell().add(new Paragraph(String.format("%.2f Ar", pu)).setFont(normalFont).setFontSize(9))
                        .setBackgroundColor(bgColor).setPadding(6).setTextAlignment(TextAlignment.RIGHT));
                    BigDecimal montantLigne = pu.multiply(BigDecimal.valueOf(ligne.getQuantite() == null ? 0 : ligne.getQuantite()));
                    table.addCell(new Cell().add(new Paragraph(String.format("%.2f Ar", montantLigne)).setFont(normalFont).setFontSize(9))
                        .setBackgroundColor(bgColor).setPadding(6).setTextAlignment(TextAlignment.RIGHT));
                    
                    rowIndex++;
                }
            }

            document.add(table);

            document.add(new Paragraph("\n"));

            Table totalTable = new Table(UnitValue.createPercentArray(new float[]{60, 40}));
            totalTable.setWidth(UnitValue.createPercentValue(50));
            totalTable.setHorizontalAlignment(HorizontalAlignment.RIGHT);

            Cell totalLabelCell = new Cell().add(new Paragraph("MONTANT TOTAL:").setFont(boldFont).setFontSize(12));
            totalLabelCell.setBorder(null);
            totalLabelCell.setTextAlignment(TextAlignment.RIGHT);
            totalLabelCell.setBackgroundColor(lightGray);
            totalLabelCell.setPadding(10);
            totalTable.addCell(totalLabelCell);

            Cell totalValueCell = new Cell().add(new Paragraph(String.format("%.2f Ar", devis.getMontantTotal() != null ? devis.getMontantTotal() : BigDecimal.ZERO)).setFont(boldFont).setFontSize(12).setFontColor(primaryColor));
            totalValueCell.setTextAlignment(TextAlignment.RIGHT);
            totalValueCell.setBackgroundColor(lightGray);
            totalValueCell.setPadding(10);
            totalTable.addCell(totalValueCell);

            document.add(totalTable);
            
            // Pied de page
            document.add(new Paragraph("\n\n"));
            Paragraph footer = new Paragraph("Merci pour votre confiance - PRESTIGE")
                .setFont(normalFont)
                .setFontSize(9)
                .setFontColor(new DeviceRgb(128, 128, 128))
                .setTextAlignment(TextAlignment.CENTER);
            document.add(footer);

            document.close();
        } catch (IOException ex) {
            throw new RuntimeException("Erreur génération PDF devis: " + ex.getMessage(), ex);
        }

        return new ByteArrayInputStream(out.toByteArray());
    }

    public ByteArrayInputStream generateFactureFournisseurPdf(FactureFournisseur facture) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc, PageSize.A4);
            document.setMargins(40, 40, 40, 40);

            PdfFont titleFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            PdfFont labelFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            PdfFont normalFont = PdfFontFactory.createFont(StandardFonts.HELVETICA);
            
            DeviceRgb primaryColor = new DeviceRgb(41, 128, 185);
            DeviceRgb accentColor = new DeviceRgb(52, 152, 219);
            DeviceRgb lightGray = new DeviceRgb(245, 245, 245);
            DeviceRgb successColor = new DeviceRgb(46, 204, 113);
            DeviceRgb white = new DeviceRgb(255, 255, 255);

            // En-tête avec nom de la société
            Table headerTable = new Table(UnitValue.createPercentArray(new float[]{50, 50})).useAllAvailableWidth();
            headerTable.setBorder(null);
            
            Cell logoCell = new Cell().add(
                new Paragraph("PRESTIGE")
                    .setFont(titleFont)
                    .setFontSize(24)
                    .setFontColor(primaryColor)
                    .setBold()
            ).setBorder(null).setVerticalAlignment(VerticalAlignment.MIDDLE);
            headerTable.addCell(logoCell);
            
            Cell infoCell = new Cell().add(
                new Paragraph("Gestion d'achats et stocks")
                    .setFont(normalFont)
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.RIGHT)
            ).setBorder(null).setVerticalAlignment(VerticalAlignment.MIDDLE);
            headerTable.addCell(infoCell);
            
            document.add(headerTable);
            
            // Ligne de séparation
            document.add(new Paragraph("\n").setMarginTop(-10));
            Table separator = new Table(1).useAllAvailableWidth();
            separator.setBorder(new SolidBorder(primaryColor, 2));
            separator.addCell(new Cell().add(new Paragraph("")).setBorder(null).setHeight(2).setBackgroundColor(primaryColor));
            document.add(separator);

            document.add(new Paragraph("\n"));

            // Titre du document
            Paragraph title = new Paragraph("FACTURE FOURNISSEUR")
                .setFont(titleFont)
                .setFontSize(18)
                .setFontColor(primaryColor)
                .setTextAlignment(TextAlignment.CENTER);
            document.add(title);
            
            Paragraph numFacture = new Paragraph("N° " + facture.getId())
                .setFont(labelFont)
                .setFontSize(11)
                .setFontColor(primaryColor)
                .setTextAlignment(TextAlignment.CENTER);
            document.add(numFacture);

            document.add(new Paragraph("\n"));

            Table info = new Table(UnitValue.createPercentArray(new float[]{35, 65})).useAllAvailableWidth();
            
            info.addCell(new Cell().add(new Paragraph("Date de facture:").setFont(labelFont).setFontSize(10)).setBackgroundColor(lightGray).setBorder(null).setPadding(8));
            info.addCell(new Cell().add(new Paragraph(facture.getDateCreation() != null ? facture.getDateCreation().toString() : "").setFont(normalFont).setFontSize(10)).setBorder(null).setPadding(8));
            
            info.addCell(new Cell().add(new Paragraph("Fournisseur:").setFont(labelFont).setFontSize(10)).setBackgroundColor(lightGray).setBorder(null).setPadding(8));
            info.addCell(new Cell().add(new Paragraph(facture.getBonCommande().getFournisseur() != null ? 
                facture.getBonCommande().getFournisseur().getLibelle() : "").setFont(normalFont).setFontSize(10)).setBorder(null).setPadding(8));
            
            info.addCell(new Cell().add(new Paragraph("Bon de commande:").setFont(labelFont).setFontSize(10)).setBackgroundColor(lightGray).setBorder(null).setPadding(8));
            info.addCell(new Cell().add(new Paragraph("BC-" + facture.getBonCommande().getId()).setFont(normalFont).setFontSize(10)).setBorder(null).setPadding(8));
            
            info.addCell(new Cell().add(new Paragraph("Statut:").setFont(labelFont).setFontSize(10)).setBackgroundColor(lightGray).setBorder(null).setPadding(8));
            String statutText = facture.getMouvementCaisse() != null ? "Payé" :
                               (facture.getEstValide() == null ? "En attente de validation" : 
                               (facture.getEstValide() ? "Conforme" : "En litige (Non conforme)"));
            DeviceRgb statutColor = facture.getMouvementCaisse() != null ? successColor : primaryColor;
            info.addCell(new Cell().add(new Paragraph(statutText).setFont(labelFont).setFontSize(10).setFontColor(statutColor)).setBorder(null).setPadding(8));
            
            if (facture.getMouvementCaisse() != null) {
                info.addCell(new Cell().add(new Paragraph("Date de paiement:").setFont(labelFont).setFontSize(10)).setBackgroundColor(lightGray).setBorder(null).setPadding(8));
                info.addCell(new Cell().add(new Paragraph(facture.getMouvementCaisse().getDateCreation() != null ? 
                    facture.getMouvementCaisse().getDateCreation().toString() : "").setFont(normalFont).setFontSize(10)).setBorder(null).setPadding(8));
            }
            
            document.add(info);

            document.add(new Paragraph("\n"));
            
            Paragraph articlesTitle = new Paragraph("Détail des articles")
                .setFont(labelFont)
                .setFontSize(12)
                .setFontColor(primaryColor);
            document.add(articlesTitle);
            document.add(new Paragraph("\n").setMarginTop(-5));

            Table table = new Table(UnitValue.createPercentArray(new float[]{40, 15, 20, 25})).useAllAvailableWidth();
            
            table.addHeaderCell(new Cell().add(new Paragraph("Article").setFont(labelFont).setFontSize(10).setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(primaryColor).setPadding(8).setTextAlignment(TextAlignment.LEFT));
            table.addHeaderCell(new Cell().add(new Paragraph("Quantité").setFont(labelFont).setFontSize(10).setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(primaryColor).setPadding(8).setTextAlignment(TextAlignment.CENTER));
            table.addHeaderCell(new Cell().add(new Paragraph("Prix unitaire").setFont(labelFont).setFontSize(10).setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(primaryColor).setPadding(8).setTextAlignment(TextAlignment.RIGHT));
            table.addHeaderCell(new Cell().add(new Paragraph("Montant").setFont(labelFont).setFontSize(10).setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(primaryColor).setPadding(8).setTextAlignment(TextAlignment.RIGHT));

            if (facture.getBonCommande().getDemandeAchat() != null && 
                facture.getBonCommande().getDemandeAchat().getLignes() != null) {
                int rowIndex = 0;
                for (DemandeAchatLigne ligne : facture.getBonCommande().getDemandeAchat().getLignes()) {
                    DeviceRgb bgColor = (rowIndex % 2 == 0) ? white : lightGray;
                    
                    table.addCell(new Cell().add(new Paragraph(ligne.getArticle().getLibelle()).setFont(normalFont).setFontSize(9))
                        .setBackgroundColor(bgColor).setPadding(6));
                    table.addCell(new Cell().add(new Paragraph(String.valueOf(ligne.getQuantite())).setFont(normalFont).setFontSize(9))
                        .setBackgroundColor(bgColor).setPadding(6).setTextAlignment(TextAlignment.CENTER));

                    BigDecimal prixUnitaire = BigDecimal.ZERO;
                    if (facture.getBonCommande().getFournisseur() != null) {
                        List<FournisseurArticlePrix> prixList = prixRepository.findPrixActifs(
                            ligne.getArticle().getId(), 
                            facture.getBonCommande().getFournisseur().getId()
                        );
                        if (!prixList.isEmpty()) {
                            prixUnitaire = prixList.get(0).getMontant();
                        }
                    }

                    table.addCell(new Cell().add(new Paragraph(String.format("%.2f Ar", prixUnitaire)).setFont(normalFont).setFontSize(9))
                        .setBackgroundColor(bgColor).setPadding(6).setTextAlignment(TextAlignment.RIGHT));
                    BigDecimal montantLigne = prixUnitaire.multiply(new BigDecimal(ligne.getQuantite() == null ? 0 : ligne.getQuantite()));
                    table.addCell(new Cell().add(new Paragraph(String.format("%.2f Ar", montantLigne)).setFont(normalFont).setFontSize(9))
                        .setBackgroundColor(bgColor).setPadding(6).setTextAlignment(TextAlignment.RIGHT));
                    
                    rowIndex++;
                }
            }

            document.add(table);

            document.add(new Paragraph("\n"));

            Table totalTable = new Table(UnitValue.createPercentArray(new float[]{60, 40}));
            totalTable.setWidth(UnitValue.createPercentValue(50));
            totalTable.setHorizontalAlignment(HorizontalAlignment.RIGHT);
            
            Cell totalLabelCell = new Cell().add(new Paragraph("MONTANT TOTAL:").setFont(labelFont).setFontSize(12));
            totalLabelCell.setBorder(null);
            totalLabelCell.setTextAlignment(TextAlignment.RIGHT);
            totalLabelCell.setBackgroundColor(lightGray);
            totalLabelCell.setPadding(10);
            totalTable.addCell(totalLabelCell);
            
            Cell totalValueCell = new Cell().add(new Paragraph(String.format("%.2f Ar", facture.getMontant())).setFont(labelFont).setFontSize(12).setFontColor(primaryColor));
            totalValueCell.setTextAlignment(TextAlignment.RIGHT);
            totalValueCell.setBackgroundColor(lightGray);
            totalValueCell.setPadding(10);
            totalTable.addCell(totalValueCell);

            // Afficher le montant payé
            BigDecimal paidAmount = facture.getMouvementCaisse() != null ? facture.getMontant() : BigDecimal.ZERO;

            Cell paidLabelCell = new Cell().add(new Paragraph("Montant payé:").setFont(labelFont).setFontSize(11));
            paidLabelCell.setBorder(null);
            paidLabelCell.setTextAlignment(TextAlignment.RIGHT);
            paidLabelCell.setPadding(8);
            totalTable.addCell(paidLabelCell);
            
            Cell paidValueCell = new Cell().add(new Paragraph(String.format("%.2f Ar", paidAmount)).setFont(labelFont).setFontSize(11).setFontColor(successColor));
            paidValueCell.setTextAlignment(TextAlignment.RIGHT);
            paidValueCell.setPadding(8);
            totalTable.addCell(paidValueCell);
            
            document.add(totalTable);
            
            // Pied de page
            document.add(new Paragraph("\n\n"));
            Paragraph footer = new Paragraph("Merci pour votre confiance - PRESTIGE")
                .setFont(normalFont)
                .setFontSize(9)
                .setFontColor(new DeviceRgb(128, 128, 128))
                .setTextAlignment(TextAlignment.CENTER);
            document.add(footer);

            document.close();
        } catch (IOException ex) {
            throw new RuntimeException("Erreur génération PDF facture: " + ex.getMessage(), ex);
        }

        return new ByteArrayInputStream(out.toByteArray());
    }
}
