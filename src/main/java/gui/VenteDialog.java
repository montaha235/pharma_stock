package gui;

import model.Produit;
import service.StockManager;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.text.NumberFormat;

public class VenteDialog extends JDialog {
    private Produit produit;
    private JSpinner quantiteSpinner;
    private JLabel lblTotal;
    private boolean venteEffectuee = false;
    
    public VenteDialog(JFrame parent, Produit produit) {
        super(parent, "Vente - " + produit.getNom(), true);
        this.produit = produit;
        initUI();
    }
    
    private void initUI() {
        setSize(450, 350);
        setLocationRelativeTo(getParent());
        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout());
        
        // Header
        JPanel header = new JPanel();
        header.setBackground(new Color(41, 128, 185));
        header.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("💰 Nouvelle Vente");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        header.add(titleLabel);
        
        // Contenu
        JPanel content = new JPanel(new GridBagLayout());
        content.setBorder(new EmptyBorder(20, 20, 20, 20));
        content.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Info produit
        gbc.gridx = 0; gbc.gridy = 0;
        content.add(createInfoPanel("📦 Produit", produit.getNom()), gbc);
        
        gbc.gridx = 1;
        content.add(createInfoPanel("💊 Code", produit.getCode()), gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        content.add(createInfoPanel("💰 Prix unitaire", 
            String.format("%.2f €", produit.getPrixUnitaire())), gbc);
        
        gbc.gridx = 1;
        content.add(createInfoPanel("📊 Stock disponible", 
            String.valueOf(produit.getQuantiteStock())), gbc);
        
        // Quantité
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        JPanel quantitePanel = new JPanel(new BorderLayout());
        quantitePanel.setBackground(Color.WHITE);
        quantitePanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)), 
            "Quantité à vendre"));
        
        quantiteSpinner = new JSpinner(new SpinnerNumberModel(1, 1, produit.getQuantiteStock(), 1));
        quantiteSpinner.setFont(new Font("Segoe UI", Font.BOLD, 18));
        quantiteSpinner.addChangeListener(e -> calculerTotal());
        
        quantitePanel.add(quantiteSpinner, BorderLayout.CENTER);
        content.add(quantitePanel, gbc);
        
        // Total
        gbc.gridy = 3;
        JPanel totalPanel = new JPanel(new BorderLayout());
        totalPanel.setBackground(new Color(46, 204, 113, 50));
        totalPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JLabel totalLabel = new JLabel("TOTAL:");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        lblTotal = new JLabel("0.00 €");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTotal.setForeground(new Color(46, 204, 113));
        
        totalPanel.add(totalLabel, BorderLayout.WEST);
        totalPanel.add(lblTotal, BorderLayout.EAST);
        content.add(totalPanel, gbc);
        
        // Boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton btnValider = createButton("✅ Valider la vente", new Color(46, 204, 113));
        btnValider.addActionListener(e -> validerVente());
        
        JButton btnAnnuler = createButton("❌ Annuler", new Color(149, 165, 166));
        btnAnnuler.addActionListener(e -> dispose());
        
        buttonPanel.add(btnValider);
        buttonPanel.add(btnAnnuler);
        
        add(header, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        calculerTotal();
    }
    
    private JPanel createInfoPanel(String label, String value) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JLabel labelLabel = new JLabel(label);
        labelLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        labelLabel.setForeground(Color.GRAY);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        panel.add(labelLabel, BorderLayout.NORTH);
        panel.add(valueLabel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JButton createButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    private void calculerTotal() {
        int quantite = (int) quantiteSpinner.getValue();
        double total = quantite * produit.getPrixUnitaire();
        lblTotal.setText(String.format("%.2f €", total));
    }
    
    private void validerVente() {
        int quantite = (int) quantiteSpinner.getValue();
        StockManager sm = StockManager.getInstance();
        
        if (sm.vendreProduit(produit.getCode(), quantite)) {
            double total = quantite * produit.getPrixUnitaire();
            venteEffectuee = true;
            
            JOptionPane.showMessageDialog(this,
                String.format("""
                    ✅ Vente effectuée avec succès!
                    
                    Produit: %s
                    Quantité: %d
                    Total: %.2f €
                    """, produit.getNom(), quantite, total),
                "Succès", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                "❌ Erreur: Stock insuffisant!",
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public boolean isVenteEffectuee() {
        return venteEffectuee;
    }
}