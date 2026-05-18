// service/StockManager.java
package service;

import dao.ProduitDAO;
import model.Produit;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

public class StockManager {
    private static StockManager instance;
    private static final ReentrantLock lock = new ReentrantLock();
    
    // Collections
    private LinkedHashMap<String, Produit> inventaireFIFO;
    private TreeMap<LocalDate, List<Produit>> produitsParDateExpiration;
    private PriorityQueue<Produit> alertesStock;
    
    private ProduitDAO produitDAO;
    
    private StockManager() {
        produitDAO = new ProduitDAO();
        initialiserCollections();
        chargerDonnees();
    }
    
    public static StockManager getInstance() {
        if (instance == null) {
            lock.lock();
            try {
                if (instance == null) {
                    instance = new StockManager();
                }
            } finally {
                lock.unlock();
            }
        }
        return instance;
    }
    
    private void initialiserCollections() {
        inventaireFIFO = new LinkedHashMap<>();
        produitsParDateExpiration = new TreeMap<>();
        // PriorityQueue avec comparateur basé sur le niveau de stock
        alertesStock = new PriorityQueue<>((p1, p2) -> {
            int niveau1 = p1.getQuantiteStock();
            int niveau2 = p2.getQuantiteStock();
            return Integer.compare(niveau1, niveau2);
        });
    }
    
    private void chargerDonnees() {
        List<Produit> produits = produitDAO.findAll();
        for (Produit p : produits) {
            inventaireFIFO.put(p.getCode(), p);
            
            // Ajouter dans TreeMap par date expiration
            produitsParDateExpiration.computeIfAbsent(p.getDateExpiration(), 
                k -> new ArrayList<>()).add(p);
            
            // Ajouter dans PriorityQueue si alerte
            if (p.estAlerteStock()) {
                alertesStock.offer(p);
            }
        }
    }
    
    // Opérations avec transactions atomiques
    public synchronized boolean ajouterProduit(Produit produit) {
        try {
            produitDAO.save(produit);
            inventaireFIFO.put(produit.getCode(), produit);
            produitsParDateExpiration.computeIfAbsent(produit.getDateExpiration(), 
                k -> new ArrayList<>()).add(produit);
            if (produit.estAlerteStock()) {
                alertesStock.offer(produit);
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public synchronized boolean vendreProduit(String codeProduit, int quantite) {
        Produit produit = inventaireFIFO.get(codeProduit);
        if (produit == null || produit.getQuantiteStock() < quantite) {
            return false;
        }
        
        // Transaction atomique
        produit.setQuantiteStock(produit.getQuantiteStock() - quantite);
        produitDAO.update(produit);
        
        // Mettre à jour les collections
        if (produit.estAlerteStock()) {
            alertesStock.offer(produit);
        }
        
        return true;
    }
    
    public Produit getProduit(String code) {
        return inventaireFIFO.get(code);
    }
    
    public List<Produit> getAllProduits() {
        return new ArrayList<>(inventaireFIFO.values());
    }
    
    public List<Produit> getProduitsParDateExpiration(LocalDate date) {
        return produitsParDateExpiration.getOrDefault(date, new ArrayList<>());
    }
    
    public Produit getNextAlerte() {
        return alertesStock.peek();
    }
    
    public List<Produit> getToutesAlertes() {
        List<Produit> alertes = new ArrayList<>();
        PriorityQueue<Produit> tempQueue = new PriorityQueue<>(alertesStock);
        while (!tempQueue.isEmpty()) {
            alertes.add(tempQueue.poll());
        }
        return alertes;
    }
    
    public LinkedHashMap<String, Produit> getInventaireFIFO() {
        return inventaireFIFO;
    }
    
    public TreeMap<LocalDate, List<Produit>> getProduitsParDateExpiration() {
        return produitsParDateExpiration;
    }

    public List<Produit> getAlertesStock() {
        List<Produit> alertes = new ArrayList<>();
        
        for (Produit produit : getAllProduits()) {
            if (produit.estAlerteStock() || produit.estEnRupture()) {
                alertes.add(produit);
            }
        }
        
        return alertes;
    }
}