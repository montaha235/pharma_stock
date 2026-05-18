package service;

import model.Produit;

//service/AlerteRuptureStock.java
public class AlerteRuptureStock extends AlerteStock {
 @Override
 protected boolean verifierCondition(Produit produit) {
     return produit.estEnRupture();
 }
 
 @Override
 protected String genererMessage(Produit produit) {
     return String.format("RUPTURE DE STOCK : %s (%s) - Plus d'unités disponibles",
         produit.getNom(), produit.getCode());
 }
}