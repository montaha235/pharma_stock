// AlertesDialog.java
package gui;

import model.Produit;
import service.StockManager;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class AlertesDialog extends JDialog {
    
    public AlertesDialog(JFrame parent) {
        super(parent, "Alertes Stock", true);
        initUI();
    }
    
    private void initUI() {
        setSize(600, 400);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());
        
        JPanel header = new JPanel();
        header.setBackground(new Color(241, 196, 15));
        header.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JLabel titleLabel = new JLabel("⚠️ Alertes de Stock");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        header.add(titleLabel);
        
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        StockManager sm = StockManager.getInstance();
        List<Produit> alertes = sm.getToutesAlertes();
        
        if (alertes.isEmpty()) {
            JLabel noAlert = new JLabel("✅ Aucune alerte de stock à afficher");
            noAlert.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            noAlert.setAlignmentX(Component.CENTER_ALIGNMENT);
            content.add(noAlert);
        } else {
            for (Produit p : alertes) {
                content.add(createAlerteCard(p));
                content.add(Box.createVerticalStrut(10));
            }
        }
        
        JScrollPane scrollPane = new JScrollPane(content);
        
        JButton btnFermer = new JButton("Fermer");
        btnFermer.addActionListener(e -> dispose());
        
        add(header, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(btnFermer, BorderLayout.SOUTH);
    }
    
    private JPanel createAlerteCard(Produit p) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        String niveau = p.getNiveauStock();
        String emoji = niveau.equals("RUPTURE") ? "🔴" : "🟠";
        
        JLabel titleLabel = new JLabel(emoji + " " + p.getNom() + " (" + p.getCode() + ")");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        JLabel infoLabel = new JLabel(String.format(
            "Stock restant: %d unités | Seuil: %d | Expiration: %s",
            p.getQuantiteStock(), p.getSeuilAlerte(), p.getDateExpiration()));
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        infoLabel.setForeground(Color.GRAY);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(infoLabel, BorderLayout.CENTER);
        
        return card;
    }
}