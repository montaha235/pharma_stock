package model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "medicaments")
@PrimaryKeyJoinColumn(name = "produit_id")
public class Medicament extends Produit {
    
    @Column(name = "principe_actif", nullable = false, columnDefinition = "VARCHAR(255) DEFAULT ''")
    private String principeActif;
    
    @Column(name = "prescription")
    private String prescription;
    
    @Column(name = "dosage")
    private double dosage;
    
    @Column(name = "forme")
    private String forme;
    
    // Constructeur par défaut
    public Medicament() {
        super();
        this.principeActif = "";
        this.prescription = "Libre";
        this.dosage = 0;
        this.forme = "Comprimé";
    }
    
    // Constructeur avec tous les paramètres
    public Medicament(String code, String nom, String fabricant, int quantiteStock,
                      double prixUnitaire, LocalDate dateExpiration,
                      String principeActif, String prescription, double dosage, String forme) {
        super(code, nom, fabricant, quantiteStock, prixUnitaire, dateExpiration);
        this.principeActif = principeActif != null ? principeActif : "";
        this.prescription = prescription != null ? prescription : "Libre";
        this.dosage = dosage;
        this.forme = forme != null ? forme : "Comprimé";
    }
    
    // Getters
    public String getPrincipeActif() {
        return principeActif;
    }
    
    public String getPrescription() {
        return prescription;
    }
    
    public double getDosage() {
        return dosage;
    }
    
    public String getForme() {
        return forme;
    }
    
    // Setters
    public void setPrincipeActif(String principeActif) {
        this.principeActif = principeActif != null ? principeActif : "";
    }
    
    public void setPrescription(String prescription) {
        this.prescription = prescription != null ? prescription : "Libre";
    }
    
    public void setDosage(double dosage) {
        this.dosage = dosage;
    }
    
    public void setForme(String forme) {
        this.forme = forme != null ? forme : "Comprimé";
    }
    
    @Override
    public String getCategorie() {
        return "MÉDICAMENT";
    }
    
    @Override
    public String toString() {
        return String.format("Médicament{code='%s', nom='%s', principeActif='%s', dosage=%.1fmg, stock=%d}",
            getCode(), getNom(), principeActif, dosage, getQuantiteStock());
    }
}