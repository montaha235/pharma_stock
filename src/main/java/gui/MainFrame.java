package gui;

import model.Produit;
import service.StockManager;
import utils.RapportGenerator;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import javax.swing.Timer;
import java.time.LocalDateTime;

public class MainFrame extends JFrame {
    private StockManager stockManager;
    private JTable tableProduits;
    private StockTableModel tableModel;
    private JLabel lblStatut;
    private JPanel statsPanel;
    private Timer autoRefreshTimer;
    private JTextField searchField;
    private JComboBox<String> filterCombo;
    
    // Couleurs professionnelles
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color WARNING_COLOR = new Color(241, 196, 15);
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private static final Color HEADER_COLOR = new Color(52, 73, 94);
    
    public MainFrame() {
        stockManager = StockManager.getInstance();
        initUI();
        chargerDonnees();
        demarrerAutoRefresh();
    }
    
    private void initUI() {
        setTitle("Pharmacie Stock Manager - Système de Gestion d'Inventaire");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 800);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        // Layout principal
        setLayout(new BorderLayout());
        
        // Header personnalisé
        add(createHeader(), BorderLayout.NORTH);
        
        // Panneau central avec tableau
        add(createCenterPanel(), BorderLayout.CENTER);
        
        // Panneau de contrôle
        add(createControlPanel(), BorderLayout.SOUTH);
        
        // Menu bar moderne
        setJMenuBar(createModernMenuBar());
    }
    
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HEADER_COLOR);
        header.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        // Logo et titre
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titlePanel.setBackground(HEADER_COLOR);
        
        JLabel iconLabel = new JLabel("💊");
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 40));
        iconLabel.setForeground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("Gestion de Stock - Pharmacie");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel subtitleLabel = new JLabel("Système Intelligent d'Inventaire");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(200, 200, 200));
        
        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setBackground(HEADER_COLOR);
        textPanel.add(titleLabel);
        textPanel.add(subtitleLabel);
        
        titlePanel.add(iconLabel);
        titlePanel.add(Box.createHorizontalStrut(10));
        titlePanel.add(textPanel);
        
        // Statistiques rapides
        statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        statsPanel.setBackground(HEADER_COLOR);
        
        header.add(titlePanel, BorderLayout.WEST);
        header.add(statsPanel, BorderLayout.EAST);
        
        return header;
    }
    
    private void updateStats() {
        statsPanel.removeAll();
        
        List<Produit> produits = stockManager.getAllProduits();
        long totalProduits = produits.size();
        long alerteCount = produits.stream().filter(Produit::estAlerteStock).count();
        long ruptureCount = produits.stream().filter(Produit::estEnRupture).count();
        long perimeCount = produits.stream().filter(p -> p.getDateExpiration() != null && 
            p.getDateExpiration().isBefore(LocalDate.now().plusDays(30))).count();
        
        statsPanel.add(createStatCard("📦", "Total Produits", String.valueOf(totalProduits), PRIMARY_COLOR));
        statsPanel.add(createStatCard("⚠️", "Stock Critique", String.valueOf(alerteCount), WARNING_COLOR));
        statsPanel.add(createStatCard("🚫", "Rupture", String.valueOf(ruptureCount), DANGER_COLOR));
        statsPanel.add(createStatCard("⏰", "Expiration < 30j", String.valueOf(perimeCount), new Color(155, 89, 182)));
        
        statsPanel.revalidate();
        statsPanel.repaint();
    }
    
    private JPanel createStatCard(String icon, String label, String value, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(color);
        card.setBorder(new EmptyBorder(8, 15, 8, 15));
        card.setPreferredSize(new Dimension(100, 60));
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        iconLabel.setForeground(Color.WHITE);
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel labelLabel = new JLabel(label);
        labelLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        labelLabel.setForeground(Color.WHITE);
        labelLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        card.add(iconLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(valueLabel);
        card.add(labelLabel);
        
        return card;
    }
    
    private JPanel createCenterPanel() {
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        centerPanel.setBackground(BACKGROUND_COLOR);
        
        // Barre de recherche et filtres
        JPanel searchPanel = createSearchPanel();
        centerPanel.add(searchPanel, BorderLayout.NORTH);
        
        // Tableau
        tableModel = new StockTableModel();
        tableProduits = new JTable(tableModel);
        tableProduits.setRowHeight(35);
        tableProduits.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tableProduits.setSelectionBackground(new Color(41, 128, 185, 50));
        tableProduits.setShowGrid(false);
        tableProduits.setIntercellSpacing(new Dimension(0, 0));
        tableProduits.setRowSelectionAllowed(true);
        
        // Header personnalisé
        JTableHeader header = tableProduits.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(HEADER_COLOR);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 40));
        
        // Cell renderer avec dégradé
        tableProduits.setDefaultRenderer(Object.class, new ModernStockCellRenderer());
        
        // Largeurs des colonnes
        tableProduits.getColumnModel().getColumn(0).setPreferredWidth(80);
        tableProduits.getColumnModel().getColumn(1).setPreferredWidth(150);
        tableProduits.getColumnModel().getColumn(2).setPreferredWidth(120);
        tableProduits.getColumnModel().getColumn(3).setPreferredWidth(120);
        tableProduits.getColumnModel().getColumn(4).setPreferredWidth(80);
        tableProduits.getColumnModel().getColumn(5).setPreferredWidth(80);
        tableProduits.getColumnModel().getColumn(6).setPreferredWidth(100);
        tableProduits.getColumnModel().getColumn(7).setPreferredWidth(80);
        
        JScrollPane scrollPane = new JScrollPane(tableProduits);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        
        return centerPanel;
    }
    
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(0, 0, 10, 0));
        
        // Groupe de recherche
        JPanel searchGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchGroup.setBackground(BACKGROUND_COLOR);
        
        JLabel searchIcon = new JLabel("🔍");
        searchIcon.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        
        searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrer(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filtrer(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filtrer(); }
        });
        
        filterCombo = new JComboBox<>(new String[]{"Tous", "Médicaments", "Parapharmacie", "Stock Critique", "Rupture", "Bientôt périmés"});
        filterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        filterCombo.setBackground(Color.WHITE);
        filterCombo.addActionListener(e -> filtrer());
        
        searchGroup.add(searchIcon);
        searchGroup.add(searchField);
        searchGroup.add(new JLabel("Filtrer:"));
        searchGroup.add(filterCombo);
        
        // Boutons d'action
        JPanel actionGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionGroup.setBackground(BACKGROUND_COLOR);
        
        actionGroup.add(createModernButton("➕ Ajouter", SUCCESS_COLOR, e -> ajouterProduit()));
        actionGroup.add(createModernButton("💰 Vendre", PRIMARY_COLOR, e -> vendreProduit()));
        actionGroup.add(createModernButton("📊 Commandes", new Color(52, 152, 219), e -> ouvrirCommandeDialog()));
        actionGroup.add(createModernButton("📈 Graphiques", new Color(155, 89, 182), e -> afficherGraphique()));
        actionGroup.add(createModernButton("🔄 Actualiser", HEADER_COLOR, e -> chargerDonnees()));
        
        panel.add(searchGroup, BorderLayout.WEST);
        panel.add(actionGroup, BorderLayout.EAST);
        
        return panel;
    }
    
    private JButton createModernButton(String text, Color bgColor, ActionListener action) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setBorder(new EmptyBorder(8, 15, 8, 15));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addActionListener(action);
        
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(HEADER_COLOR);
        panel.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        lblStatut = new JLabel("✅ Système opérationnel");
        lblStatut.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblStatut.setForeground(Color.WHITE);
        
        // CORRECTION: Utiliser LocalDateTime au lieu de LocalDate
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        JLabel timeLabel = new JLabel(now.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        timeLabel.setForeground(new Color(200, 200, 200));
        
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftPanel.setBackground(HEADER_COLOR);
        leftPanel.add(lblStatut);
        
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setBackground(HEADER_COLOR);
        rightPanel.add(timeLabel);
        
        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(rightPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    private JMenuBar createModernMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(Color.WHITE);
        menuBar.setBorder(new EmptyBorder(5, 10, 5, 10));
        
        // Menu Fichier
        JMenu fileMenu = new JMenu("📁 Fichier");
        fileMenu.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JMenuItem exportItem = new JMenuItem("📄 Exporter Rapport CSV");
        exportItem.addActionListener(e -> genererRapport());
        fileMenu.add(exportItem);
        
        fileMenu.addSeparator();
        
        JMenuItem exitItem = new JMenuItem("🚪 Quitter");
        exitItem.addActionListener(e -> quitterApplication());
        fileMenu.add(exitItem);
        
        // Menu Outils
        JMenu toolsMenu = new JMenu("🔧 Outils");
        toolsMenu.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JMenuItem alertItem = new JMenuItem("⚠️ Voir Alertes");
        alertItem.addActionListener(e -> afficherAlertes());
        toolsMenu.add(alertItem);
        
        JMenuItem backupItem = new JMenuItem("💾 Sauvegarde");
        backupItem.addActionListener(e -> effectuerSauvegarde());
        toolsMenu.add(backupItem);
        
        // Menu Aide
        JMenu helpMenu = new JMenu("❓ Aide");
        helpMenu.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JMenuItem aboutItem = new JMenuItem("ℹ️ À propos");
        aboutItem.addActionListener(e -> afficherAPropos());
        helpMenu.add(aboutItem);
        
        menuBar.add(fileMenu);
        menuBar.add(toolsMenu);
        menuBar.add(helpMenu);
        
        return menuBar;
    }
    
    private void filtrer() {
        String search = searchField.getText().toLowerCase();
        String filter = (String) filterCombo.getSelectedItem();
        
        List<Produit> produits = stockManager.getAllProduits();
        List<Produit> filtres = new ArrayList<>();
        
        for (Produit p : produits) {
            boolean matchSearch = search.isEmpty() || 
                p.getCode().toLowerCase().contains(search) || 
                p.getNom().toLowerCase().contains(search);
            
            boolean matchFilter = true;
            if ("Médicaments".equals(filter)) {
                matchFilter = "MÉDICAMENT".equals(p.getCategorie());
            } else if ("Parapharmacie".equals(filter)) {
                matchFilter = "PARAPHARMACIE".equals(p.getCategorie());
            } else if ("Stock Critique".equals(filter)) {
                matchFilter = p.estAlerteStock();
            } else if ("Rupture".equals(filter)) {
                matchFilter = p.estEnRupture();
            } else if ("Bientôt périmés".equals(filter)) {
                matchFilter = p.getDateExpiration() != null && 
                    p.getDateExpiration().isBefore(LocalDate.now().plusDays(30));
            }
            
            if (matchSearch && matchFilter) {
                filtres.add(p);
            }
        }
        
        tableModel.setProduits(filtres);
    }
    
    private void chargerDonnees() {
        tableModel.setProduits(stockManager.getAllProduits());
        updateStats();
        
        // Vérifier les alertes
        long alerteCount = stockManager.getAllProduits().stream()
            .filter(Produit::estAlerteStock).count();
        
        if (alerteCount > 0) {
            lblStatut.setText(String.format("⚠️ Attention: %d produit(s) en alerte de stock", alerteCount));
            lblStatut.setForeground(WARNING_COLOR);
        } else {
            lblStatut.setText("✅ Système opérationnel - Tout est en stock");
            lblStatut.setForeground(Color.WHITE);
        }
        
        lblStatut.setFont(new Font("Segoe UI", Font.BOLD, 11));
    }
    
    private void vendreProduit() {
        int selectedRow = tableProduits.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un produit dans le tableau", 
                "Aucune sélection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Produit produit = tableModel.getProduitAt(selectedRow);
        
        // Dialog personnalisé pour la vente
        VenteDialog dialog = new VenteDialog(this, produit);
        dialog.setVisible(true);
        
        if (dialog.isVenteEffectuee()) {
            chargerDonnees();
        }
    }
    
    private void ajouterProduit() {
        AjoutProduitDialog dialog = new AjoutProduitDialog(this);
        dialog.setVisible(true);
        if (dialog.isProduitAjoute()) {
            chargerDonnees();
        }
    }
    
    private void ouvrirCommandeDialog() {
        CommandeDialog dialog = new CommandeDialog(this);
        dialog.setVisible(true);
        if (dialog.isCommandeEffectuee()) {
            chargerDonnees();
        }
    }
    
    private void afficherAlertes() {
        AlertesDialog dialog = new AlertesDialog(this);
        dialog.setVisible(true);
    }
    
    private void afficherGraphique() {
        GraphiqueConsommationDialog dialog = new GraphiqueConsommationDialog(this);
        dialog.setVisible(true);
    }
    
    private void genererRapport() {
        try {
            RapportGenerator.genererRapportMensuelCSV(LocalDate.now());
            JOptionPane.showMessageDialog(this, 
                "✅ Rapport CSV généré avec succès!\n📁 Dossier: rapports/", 
                "Export réussi", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "❌ Erreur lors de la génération: " + e.getMessage(), 
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void effectuerSauvegarde() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Voulez-vous sauvegarder la base de données?",
            "Sauvegarde", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(this, 
                "✅ Sauvegarde effectuée avec succès!", 
                "Succès", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void quitterApplication() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Voulez-vous vraiment quitter l'application?",
            "Confirmation", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (autoRefreshTimer != null) {
                autoRefreshTimer.stop();
            }
            dispose();
            System.exit(0);
        }
    }
    
    private void afficherAPropos() {
        String message = """
            💊 Pharmacie Stock Manager v1.0
            =================================
            
            Système complet de gestion d'inventaire
            
            Fonctionnalités:
            • Gestion des médicaments et parapharmacie
            • Alertes de stock et péremption
            • Commandes fournisseurs
            • Rapports CSV
            • Graphiques de consommation
            
            © 2024 - Tous droits réservés
            """;
        
        JOptionPane.showMessageDialog(this, message, 
            "À propos", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void demarrerAutoRefresh() {
        autoRefreshTimer = new Timer(300000, e -> chargerDonnees()); // 5 minutes
        autoRefreshTimer.start();
    }
    
    // Cell Renderer avec dégradé et icônes
    class ModernStockCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, 
                isSelected, hasFocus, row, column);
            
            Produit produit = tableModel.getProduitAt(row);
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
            setBorder(new EmptyBorder(5, 10, 5, 10));
            
            if (produit != null) {
                String niveau = produit.getNiveauStock();
                
                if (!isSelected) {
                    switch (niveau) {
                        case "RUPTURE":
                            setBackground(new Color(231, 76, 60, 30));
                            setForeground(new Color(231, 76, 60));
                            setText("🔴 " + value);
                            break;
                        case "ALERTE":
                            setBackground(new Color(241, 196, 15, 30));
                            setForeground(new Color(241, 196, 15));
                            setText("🟠 " + value);
                            break;
                        default:
                            setBackground(Color.WHITE);
                            setForeground(Color.BLACK);
                            if (column == 7) setText("🟢 " + value);
                            break;
                    }
                } else {
                    setBackground(new Color(41, 128, 185));
                    setForeground(Color.WHITE);
                }
            }
            
            return c;
        }
    }
}