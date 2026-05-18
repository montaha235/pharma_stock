package model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "parapharmacie")
@PrimaryKeyJoinColumn(name = "produit_id")
public class Parapharmacie extends Produit {
    
    @Column(name = "type", columnDefinition = "VARCHAR(255)")
    private String type;
    
    @Column(name = "testdermatologique", columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean testDermatologique;
    
    @Column(name = "composition", columnDefinition = "TEXT")
    private String composition;
    
    // Constructeur par défaut
    public Parapharmacie() {
        super();
        this.type = "";
        this.testDermatologique = false;
        this.composition = "";
    }
    
    // Constructeur avec tous les paramètres
    public Parapharmacie(String code, String nom, String fabricant, int quantiteStock,
                         double prixUnitaire, LocalDate dateExpiration,
                         String type, boolean testDermatologique, String composition) {
        super(code, nom, fabricant, quantiteStock, prixUnitaire, dateExpiration);
        this.type = type != null ? type : "";
        this.testDermatologique = testDermatologique;
        this.composition = composition != null ? composition : "";
    }
    
    // Getters
    public String getType() {
        return type;
    }
    
    public boolean isTestDermatologique() {
        return testDermatologique;
    }
    
    public String getComposition() {
        return composition;
    }
    
    // Setters
    public void setType(String type) {
        this.type = type != null ? type : "";
    }
    
    public void setTestDermatologique(boolean testDermatologique) {
        this.testDermatologique = testDermatologique;
    }
    
    public void setComposition(String composition) {
        this.composition = composition != null ? composition : "";
    }
    
    @Override
    public String getCategorie() {
        return "PARAPHARMACIE";
    }
    
    @Override
    public String toString() {
        return String.format("Parapharmacie{code='%s', nom='%s', type='%s', testDermatologique=%s, stock=%d}",
            getCode(), getNom(), type, testDermatologique ? "Oui" : "Non", getQuantiteStock());
    }
}