// gui/StockTableModel.java
package gui;

import model.Produit;
import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class StockTableModel extends AbstractTableModel {
    private List<Produit> produits = new ArrayList<>();
    private String[] columns = {"Code", "Nom", "Catégorie", "Fabricant", 
        "Quantité", "Prix (€)", "Date Expiration", "Niveau"};
    
    public void setProduits(List<Produit> produits) {
        this.produits = produits;
        fireTableDataChanged();
    }
    
    public Produit getProduitAt(int row) {
        return produits.get(row);
    }
    
    @Override
    public int getRowCount() {
        return produits.size();
    }
    
    @Override
    public int getColumnCount() {
        return columns.length;
    }
    
    @Override
    public String getColumnName(int column) {
        return columns[column];
    }
    
    @Override
    public Object getValueAt(int row, int column) {
        Produit p = produits.get(row);
        switch (column) {
            case 0: return p.getCode();
            case 1: return p.getNom();
            case 2: return p.getCategorie();
            case 3: return p.getFabricant();
            case 4: return p.getQuantiteStock();
            case 5: return p.getPrixUnitaire();
            case 6: return p.getDateExpiration();
            case 7: return p.getNiveauStock();
            default: return null;
        }
    }
}