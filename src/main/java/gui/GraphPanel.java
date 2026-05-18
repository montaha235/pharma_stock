package gui;

import model.Produit;
import service.StockManager;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

public class GraphPanel extends JFrame {
    
    private final StockManager stockManager;
    private JTabbedPane tabbedPane;
    private JComboBox<String> comboTypeGraph;
    private JButton btnRefresh;
    
    public GraphPanel(StockManager stockManager) {
        this.stockManager = stockManager;
        initUI();
        chargerGraphiques();
    }
    
    private void initUI() {
        setTitle("Graphiques - Gestion de Stock Pharmacie");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        setLayout(new BorderLayout());
        
        // Panel de contrôle
        JPanel panelControle = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelControle.add(new JLabel("Type de graphique :"));
        
        comboTypeGraph = new JComboBox<>(new String[]{
            "Stock par produit", 
            "Produits par catégorie",
            "Alertes de stock",
            "Valeur du stock par produit"
        });
        comboTypeGraph.addActionListener(e -> chargerGraphiques());
        panelControle.add(comboTypeGraph);
        
        btnRefresh = new JButton("Actualiser");
        btnRefresh.addActionListener(e -> chargerGraphiques());
        panelControle.add(btnRefresh);
        
        add(panelControle, BorderLayout.NORTH);
        
        // Panel pour les graphiques
        tabbedPane = new JTabbedPane();
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    private void chargerGraphiques() {
        tabbedPane.removeAll();
        String selected = (String) comboTypeGraph.getSelectedItem();
        
        if (selected != null) {
            switch (selected) {
                case "Stock par produit":
                    ajouterGraphiqueBarres();
                    break;
                case "Produits par catégorie":
                    ajouterGraphiqueCamembert();
                    break;
                case "Alertes de stock":
                    ajouterGraphiqueAlertes();
                    break;
                case "Valeur du stock par produit":
                    ajouterGraphiqueValeurStock();
                    break;
            }
        }
    }
    
    private void ajouterGraphiqueBarres() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        List<Produit> produits = stockManager.getAllProduits();
        
        // Limiter à 15 produits pour la lisibilité
        int maxProduits = Math.min(15, produits.size());
        
        for (int i = 0; i < maxProduits; i++) {
            Produit p = produits.get(i);
            dataset.addValue(p.getQuantiteStock(), "Stock", p.getNom());
        }
        
        JFreeChart chart = ChartFactory.createBarChart(
            "Stock des produits",     // Titre
            "Produits",               // Axe X
            "Quantité en stock",      // Axe Y
            dataset,                  // Données
            PlotOrientation.VERTICAL,
            true,                     // Légende
            true,                     // Tooltips
            false                     // URLs
        );
        
        ChartPanel chartPanel = new ChartPanel(chart);
        tabbedPane.addTab("Stock par produit", chartPanel);
    }
    
    private void ajouterGraphiqueCamembert() {
        DefaultPieDataset dataset = new DefaultPieDataset();
        
        Map<String, Integer> categorieCount = new HashMap<>();
        List<Produit> produits = stockManager.getAllProduits();
        
        for (Produit p : produits) {
            String categorie = p.getCategorie();
            categorieCount.put(categorie, categorieCount.getOrDefault(categorie, 0) + 1);
        }
        
        for (Map.Entry<String, Integer> entry : categorieCount.entrySet()) {
            dataset.setValue(entry.getKey(), entry.getValue());
        }
        
        JFreeChart chart = ChartFactory.createPieChart(
            "Répartition des produits par catégorie",
            dataset,
            true,    // Légende
            true,    // Tooltips
            false    // URLs
        );
        
        ChartPanel chartPanel = new ChartPanel(chart);
        tabbedPane.addTab("Catégories", chartPanel);
    }
    
    private void ajouterGraphiqueAlertes() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        List<Produit> produits = stockManager.getAllProduits();
        
        int normal = 0;
        int alerte = 0;
        int rupture = 0;
        
        for (Produit p : produits) {
            switch (p.getNiveauStock()) {
                case "NORMAL":
                    normal++;
                    break;
                case "ALERTE":
                    alerte++;
                    break;
                case "RUPTURE":
                    rupture++;
                    break;
            }
        }
        
        dataset.addValue(normal, "État", "Normal");
        dataset.addValue(alerte, "État", "Alerte");
        dataset.addValue(rupture, "État", "Rupture");
        
        JFreeChart chart = ChartFactory.createBarChart(
            "État des stocks",
            "Niveau",
            "Nombre de produits",
            dataset,
            PlotOrientation.VERTICAL,
            true,
            true,
            false
        );
        
        ChartPanel chartPanel = new ChartPanel(chart);
        tabbedPane.addTab("Alertes", chartPanel);
    }
    
    private void ajouterGraphiqueValeurStock() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        List<Produit> produits = stockManager.getAllProduits();
        
        // Limiter à 15 produits
        int maxProduits = Math.min(15, produits.size());
        
        for (int i = 0; i < maxProduits; i++) {
            Produit p = produits.get(i);
            double valeurTotale = p.getQuantiteStock() * p.getPrixUnitaire();
            dataset.addValue(valeurTotale, "Valeur (DT)", p.getNom());
        }
        
        JFreeChart chart = ChartFactory.createBarChart(
            "Valeur totale du stock par produit",
            "Produits",
            "Valeur (DT)",
            dataset,
            PlotOrientation.VERTICAL,
            true,
            true,
            false
        );
        
        ChartPanel chartPanel = new ChartPanel(chart);
        tabbedPane.addTab("Valeur du stock", chartPanel);
    }
}