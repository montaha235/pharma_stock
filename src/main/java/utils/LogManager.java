// utils/LogManager.java
package utils;

import model.Produit;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LogManager {
    private static LogManager instance;
    private static final String LOG_DIR = "logs";
    private static final String VENTES_LOG = LOG_DIR + "/ventes.log";
    private static final String ALERTES_LOG = LOG_DIR + "/alertes.log";
    
    private LogManager() {
        new File(LOG_DIR).mkdirs();
    }
    
    public static LogManager getInstance() {
        if (instance == null) {
            instance = new LogManager();
        }
        return instance;
    }
    
    public synchronized void logVente(Produit produit, int quantite, double montant) {
        String logEntry = String.format("[%s] VENTE - Produit: %s (%s), Quantité: %d, Montant: %.2f€",
            LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
            produit.getNom(), produit.getCode(), quantite, montant);
        
        try (FileWriter fw = new FileWriter(VENTES_LOG, true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {
            out.println(logEntry);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public synchronized void logAlerte(Produit produit) {
        String logEntry = String.format("[%s] ALERTE - %s - Stock: %d, Expiration: %s",
            LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
            produit.getNom(), produit.getQuantiteStock(), produit.getDateExpiration());
        
        try (FileWriter fw = new FileWriter(ALERTES_LOG, true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {
            out.println(logEntry);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public String lireLogsVentes() {
        return lireFichier(VENTES_LOG);
    }
    
    private String lireFichier(String path) {
        StringBuilder content = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                content.append(line).append("\n");
            }
        } catch (IOException e) {
            return "Aucun log disponible";
        }
        return content.toString();
    }
}