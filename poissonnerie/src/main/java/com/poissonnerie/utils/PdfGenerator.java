package com.poissonnerie.utils;

import com.poissonnerie.model.Commande;
import com.poissonnerie.model.LigneCommande;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

@Component
public class PdfGenerator {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public void genererFacture(Commande commande, HttpServletResponse response) throws IOException, DocumentException {

        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        // Titre
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
        Paragraph title = new Paragraph("POISSONNERIE FIANARANTSOA", titleFont);
        title.setAlignment(Paragraph.ALIGN_CENTER);
        document.add(title);

        // Informations entreprise
        Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 12);
        Paragraph infos = new Paragraph("Tel: 034 00 000 00 / 037 00 000 00\nEmail: contact@poissonnerie.mg", normalFont);
        infos.setAlignment(Paragraph.ALIGN_CENTER);
        document.add(infos);

        document.add(new Paragraph(" "));

        // Séparateur
        document.add(new Paragraph("─────────────────────────────────────────", normalFont));

        // Infos commande
        Paragraph commandeInfo = new Paragraph(
                "FACTURE N°: " + commande.getId() + "\n" +
                        "Date: " + commande.getDateCommande().format(DATE_FORMATTER) + "\n" +
                        "Statut: " + commande.getStatut(),
                normalFont
        );
        document.add(commandeInfo);

        document.add(new Paragraph(" "));

        // Infos client
        Paragraph clientInfo = new Paragraph(
                "Client: " + commande.getClient().getNom() + "\n" +
                        "Tél: " + commande.getClient().getTelephone(),
                normalFont
        );
        document.add(clientInfo);

        if (commande.getAdresseLivraison() != null && !commande.getAdresseLivraison().isEmpty()) {
            document.add(new Paragraph("Adresse livraison: " + commande.getAdresseLivraison(), normalFont));
        }

        document.add(new Paragraph(" "));
        document.add(new Paragraph("─────────────────────────────────────────", normalFont));

        // Tableau des produits
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{40, 15, 20, 25});

        // En-têtes
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
        table.addCell(new Phrase("Produit", headerFont));
        table.addCell(new Phrase("Prix/kg", headerFont));
        table.addCell(new Phrase("Quantité", headerFont));
        table.addCell(new Phrase("Total", headerFont));

        // Lignes
        for (LigneCommande ligne : commande.getLignes()) {
            table.addCell(ligne.getProduit().getNom());
            table.addCell(ligne.getPrixUnitaire() + " Ar");
            table.addCell(ligne.getQuantite() + " kg");
            table.addCell(ligne.getSousTotal() + " Ar");
        }

        document.add(table);

        document.add(new Paragraph("─────────────────────────────────────────", normalFont));

        // Total
        Font totalFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
        Paragraph total = new Paragraph("TOTAL: " + commande.getTotal() + " Ar", totalFont);
        total.setAlignment(Paragraph.ALIGN_RIGHT);
        document.add(total);

        document.add(new Paragraph(" "));
        document.add(new Paragraph("Merci de votre confiance ! 🐟", normalFont));
        document.add(new Paragraph("À bientôt à la Poissonnerie Fianarantsoa", normalFont));

        document.close();
    }
}