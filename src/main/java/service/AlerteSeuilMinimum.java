package service;

import model.Produit;

public class AlerteSeuilMinimum extends AlerteStock {
    @Override
    protected boolean verifierCondition(Produit produit) {
        return produit.estAlerteStock() && !produit.estEnRupture();
    }
    
    @Override
    protected String genererMessage(Produit produit) {
        return String.format("STOCK BAS : %s (%s) - Stock restant : %d (Seuil: %d)",
            produit.getNom(), produit.getCode(), 
            produit.getQuantiteStock(), produit.getSeuilAlerte());
    }
}