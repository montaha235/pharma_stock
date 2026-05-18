package model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "produits")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Produit implements Comparable<Produit> {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "code", unique = true, nullable = false, length = 50)
    private String code;
    
    @Column(name = "nom", nullable = false, length = 100)
    private String nom;
    
    @Column(name = "fabricant")
    private String fabricant;
    
    @Column(name = "quantite_stock")
    private int quantiteStock;
    
    @Column(name = "prix_unitaire")
    private double prixUnitaire;
    
    @Column(name = "date_expiration")
    private LocalDate dateExpiration;
    
    @Column(name = "seuil_alerte")
    private int seuilAlerte = 10;
    
    // Constructeurs
    public Produit() {}
    
    public Produit(String code, String nom, String fabricant, 
                   int quantiteStock, double prixUnitaire, LocalDate dateExpiration) {
        this.code = code;
        this.nom = nom;
        this.fabricant = fabricant;
        this.quantiteStock = quantiteStock;
        this.prixUnitaire = prixUnitaire;
        this.dateExpiration = dateExpiration;
    }
    
    // Getters
    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getNom() { return nom; }
    public String getFabricant() { return fabricant; }
    public int getQuantiteStock() { return quantiteStock; }
    public double getPrixUnitaire() { return prixUnitaire; }
    public LocalDate getDateExpiration() { return dateExpiration; }
    public int getSeuilAlerte() { return seuilAlerte; }
    
    // Setters
    public void setId(Long id) { this.id = id; }
    public void setCode(String code) { this.code = code; }
    public void setNom(String nom) { this.nom = nom; }
    public void setFabricant(String fabricant) { this.fabricant = fabricant; }
    public void setQuantiteStock(int quantiteStock) { this.quantiteStock = quantiteStock; }
    public void setPrixUnitaire(double prixUnitaire) { this.prixUnitaire = prixUnitaire; }
    public void setDateExpiration(LocalDate dateExpiration) { this.dateExpiration = dateExpiration; }
    public void setSeuilAlerte(int seuilAlerte) { this.seuilAlerte = seuilAlerte; }
    
    public abstract String getCategorie();
    
    public boolean estPerime() {
        return dateExpiration != null && LocalDate.now().isAfter(dateExpiration);
    }
    
    public boolean estEnRupture() {
        return quantiteStock <= 0;
    }
    
    public boolean estAlerteStock() {
        return quantiteStock <= seuilAlerte && quantiteStock > 0;
    }
    
    public String getNiveauStock() {
        if (estEnRupture()) return "RUPTURE";
        if (estAlerteStock()) return "ALERTE";
        return "NORMAL";
    }
    
    @Override
    public int compareTo(Produit autre) {
        if (this.dateExpiration == null && autre.dateExpiration == null) return 0;
        if (this.dateExpiration == null) return 1;
        if (autre.dateExpiration == null) return -1;
        return this.dateExpiration.compareTo(autre.dateExpiration);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Produit)) return false;
        Produit produit = (Produit) o;
        return Objects.equals(code, produit.code);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(code);
    }
}