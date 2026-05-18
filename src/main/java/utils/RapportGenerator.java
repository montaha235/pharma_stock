// utils/RapportGenerator.java
package utils;

import model.Produit;
import service.StockManager;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RapportGenerator {
    
    public static void genererRapportMensuelCSV(LocalDate mois) throws IOException {
        StockManager stockManager = StockManager.getInstance();
        String fileName = String.format("rapports/inventaire_%s.csv", 
            mois.format(DateTimeFormatter.ofPattern("yyyy_MM")));
        
        new File("rapports").mkdirs();
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            // En-têtes CSV
            writer.println("Code,Nom,Catégorie,Fabricant,Quantité,Prix Unitaire,Date Expiration,Niveau Stock");
            
            List<Produit> produits = stockManager.getAllProduits();
            for (Produit p : produits) {
                writer.printf("%s,%s,%s,%s,%d,%.2f,%s,%s%n",
                    p.getCode(),
                    p.getNom(),
                    p.getCategorie(),
                    p.getQuantiteStock(),
                    p.getPrixUnitaire(),
                    p.getDateExpiration(),
                    p.getNiveauStock()
                );
            }
        }
        
        System.out.println("Rapport généré : " + fileName);
    }
}