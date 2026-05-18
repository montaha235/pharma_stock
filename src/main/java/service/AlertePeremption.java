package service;

import java.time.LocalDate;

import model.Produit;

public 
class AlertePeremption extends AlerteStock {
    private int joursAlerte;
    
    public AlertePeremption(int joursAlerte) {
        this.joursAlerte = joursAlerte;
    }
    
    @Override
    protected boolean verifierCondition(Produit produit) {
        LocalDate seuil = LocalDate.now().plusDays(joursAlerte);
        return produit.getDateExpiration() != null && 
               produit.getDateExpiration().isBefore(seuil);
    }
    
    @Override
    protected String genererMessage(Produit produit) {
        return String.format("PRODUIT PRÈS DE PÉRIMER : %s (%s) - Expire le %s",
            produit.getNom(), produit.getCode(), produit.getDateExpiration());
    }
}