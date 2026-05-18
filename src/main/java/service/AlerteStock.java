// service/AlerteStock.java
package service;

import model.Produit;
import utils.LogManager;

public abstract class AlerteStock {
    
    // Template method
    public final void verifierEtAlerter(Produit produit) {
        if (verifierCondition(produit)) {
            String message = genererMessage(produit);
            envoyerAlerte(message);
            loggerAlerte(produit);
        }
    }
    
    protected abstract boolean verifierCondition(Produit produit);
    protected abstract String genererMessage(Produit produit);
    
    protected void envoyerAlerte(String message) {
        System.out.println("[ALERTE] " + message);
    }
    
    protected void loggerAlerte(Produit produit) {
        LogManager.getInstance().logAlerte(produit);
    }
}

