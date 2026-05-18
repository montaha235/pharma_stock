package gui;

import model.*;
import service.StockManager;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class AjoutProduitDialog extends JDialog {
    
    private StockManager stockManager;
    private JTabbedPane tabbedPane;
    private boolean produitAjoute = false;
    
    // Champs communs
    private JTextField txtCode, txtNom, txtFabricant, txtQuantite, txtPrix, txtSeuil;
    private JTextField txtDateExpiration;
    private JComboBox<String> cbTypeProduit;
    private JLabel lblCodeError, lblNomError, lblQuantiteError, lblPrixError, lblDateError;
    
    // Champs spécifiques Médicament
    private JTextField txtPrincipeActif, txtDosage;
    private JComboBox<String> cbPrescription, cbForme;
    
    // Champs spécifiques Parapharmacie
    private JComboBox<String> cbTypeParapharmacie;
    private JCheckBox chkTestDermatologique;
    private JTextArea txtComposition;
    
    // Labels pour les totaux
    private JLabel lblTotalStock, lblValeurStock;
    
    public AjoutProduitDialog(JFrame parent) {
        super(parent, "➕ Ajouter un Produit", true);
        this.stockManager = StockManager.getInstance();
        initUI();
    }
    
    private void initUI() {
        setSize(750, 650);
        setLocationRelativeTo(getParent());
        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout());
        
        // Header
        add(createHeader(), BorderLayout.NORTH);
        
        // Formulaire principal avec onglets
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        tabbedPane.addTab("💊 Informations Générales", createGeneralPanel());
        tabbedPane.addTab("💉 Médicament", createMedicamentPanel());
        tabbedPane.addTab("🧴 Parapharmacie", createParapharmaciePanel());
        tabbedPane.addTab("📊 Résumé", createResumePanel());
        
        add(tabbedPane, BorderLayout.CENTER);
        
        // Footer avec boutons
        add(createFooter(), BorderLayout.SOUTH);
        
        // Activer/désactiver les onglets selon le type
        cbTypeProduit.addActionListener(e -> updateTabs());
        updateTabs();
        
        // Ajouter des validateurs
        setupValidators();
        
        // Générer un code unique par défaut
        txtCode.setText(genererCodeUnique());
        
        // Mettre à jour le code quand le type change
        cbTypeProduit.addActionListener(e -> {
            txtCode.setText(genererCodeUnique());
        });
    }
    
    private String genererCodeUnique() {
        String type = (String) cbTypeProduit.getSelectedItem();
        String prefix = "Médicament".equals(type) ? "MED" : "PARA";
        
        int numero = 1;
        String code;
        do {
            code = String.format("%s%03d", prefix, numero);
            numero++;
            if (numero > 999) {
                code = prefix + System.currentTimeMillis();
                break;
            }
        } while (stockManager.getProduit(code) != null);
        
        System.out.println("Code généré: " + code);
        return code;
    }
    
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(46, 204, 113));
        header.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("➕ Nouveau Produit");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel subtitleLabel = new JLabel("Remplissez les informations ci-dessous pour ajouter un produit");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(200, 200, 200));
        
        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(subtitleLabel);
        
        header.add(textPanel, BorderLayout.WEST);
        
        return header;
    }
    
    private JPanel createGeneralPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Type de produit
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createLabel("Type de produit:", true), gbc);
        gbc.gridx = 1;
        cbTypeProduit = new JComboBox<>(new String[]{"Médicament", "Parapharmacie"});
        cbTypeProduit.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(cbTypeProduit, gbc);
        
        // Code produit
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createLabel("Code produit *:", true), gbc);
        gbc.gridx = 1;
        txtCode = new JTextField();
        txtCode.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtCode.setBorder(createTextFieldBorder());
        txtCode.setEditable(true);
        panel.add(txtCode, gbc);
        gbc.gridx = 2;
        lblCodeError = createErrorLabel();
        panel.add(lblCodeError, gbc);
        
        // Bouton Vérifier Code
        JButton btnVerifierCode = new JButton("✓ Vérifier");
        btnVerifierCode.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        btnVerifierCode.setBackground(new Color(52, 152, 219));
        btnVerifierCode.setForeground(Color.WHITE);
        btnVerifierCode.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVerifierCode.addActionListener(e -> verifierCode());
        gbc.gridx = 3;
        panel.add(btnVerifierCode, gbc);
        
        // Nom
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(createLabel("Nom du produit *:", true), gbc);
        gbc.gridx = 1;
        txtNom = new JTextField();
        txtNom.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtNom.setBorder(createTextFieldBorder());
        panel.add(txtNom, gbc);
        gbc.gridx = 2;
        lblNomError = createErrorLabel();
        panel.add(lblNomError, gbc);
        
        // Fabricant
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(createLabel("Fabricant:", false), gbc);
        gbc.gridx = 1;
        txtFabricant = new JTextField();
        txtFabricant.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtFabricant.setBorder(createTextFieldBorder());
        panel.add(txtFabricant, gbc);
        
        // Quantité
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(createLabel("Quantité initiale *:", true), gbc);
        gbc.gridx = 1;
        txtQuantite = new JTextField();
        txtQuantite.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtQuantite.setBorder(createTextFieldBorder());
        panel.add(txtQuantite, gbc);
        gbc.gridx = 2;
        lblQuantiteError = createErrorLabel();
        panel.add(lblQuantiteError, gbc);
        
        // Prix unitaire (DNT)
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(createLabel("Prix unitaire (DNT) *:", true), gbc);
        gbc.gridx = 1;
        txtPrix = new JTextField();
        txtPrix.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtPrix.setBorder(createTextFieldBorder());
        panel.add(txtPrix, gbc);
        gbc.gridx = 2;
        lblPrixError = createErrorLabel();
        panel.add(lblPrixError, gbc);
        
        // Seuil d'alerte
        gbc.gridx = 0; gbc.gridy = 6;
        panel.add(createLabel("Seuil d'alerte:", false), gbc);
        gbc.gridx = 1;
        txtSeuil = new JTextField("10");
        txtSeuil.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtSeuil.setBorder(createTextFieldBorder());
        panel.add(txtSeuil, gbc);
        
        // Date d'expiration
        gbc.gridx = 0; gbc.gridy = 7;
        panel.add(createLabel("Date d'expiration (AAAA-MM-JJ) *:", true), gbc);
        gbc.gridx = 1;
        txtDateExpiration = new JTextField(LocalDate.now().plusYears(2).toString());
        txtDateExpiration.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtDateExpiration.setBorder(createTextFieldBorder());
        panel.add(txtDateExpiration, gbc);
        gbc.gridx = 2;
        lblDateError = createErrorLabel();
        panel.add(lblDateError, gbc);
        
        return panel;
    }
    
    // Méthode pour vérifier si un code existe déjà
    private void verifierCode() {
        String code = txtCode.getText().trim();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez saisir un code à vérifier", "Code vide", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Produit existing = stockManager.getProduit(code);
        if (existing != null) {
            JOptionPane.showMessageDialog(this,
                "❌ Le code '" + code + "' existe déjà!\n" +
                "Produit: " + existing.getNom() + "\n" +
                "Type: " + existing.getCategorie() + "\n" +
                "Stock: " + existing.getQuantiteStock(),
                "Code existant", JOptionPane.ERROR_MESSAGE);
            lblCodeError.setText("⚠️ Code existe déjà");
            txtCode.setBackground(new Color(255, 200, 200));
        } else {
            JOptionPane.showMessageDialog(this,
                "✅ Le code '" + code + "' est disponible!",
                "Code disponible", JOptionPane.INFORMATION_MESSAGE);
            lblCodeError.setText("");
            txtCode.setBackground(Color.WHITE);
        }
    }
    
    private JPanel createMedicamentPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Principe actif
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createLabel("Principe actif:", true), gbc);
        gbc.gridx = 1;
        txtPrincipeActif = new JTextField();
        txtPrincipeActif.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtPrincipeActif.setBorder(createTextFieldBorder());
        panel.add(txtPrincipeActif, gbc);
        
        // Type de prescription
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createLabel("Prescription:", true), gbc);
        gbc.gridx = 1;
        cbPrescription = new JComboBox<>(new String[]{"Libre", "Ordonnance simple", "Ordonnance sécurisée", "Liste I", "Liste II", "Stupéfiant"});
        cbPrescription.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(cbPrescription, gbc);
        
        // Dosage (mg)
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(createLabel("Dosage (mg):", true), gbc);
        gbc.gridx = 1;
        txtDosage = new JTextField();
        txtDosage.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtDosage.setBorder(createTextFieldBorder());
        panel.add(txtDosage, gbc);
        
        // Forme pharmaceutique
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(createLabel("Forme:", true), gbc);
        gbc.gridx = 1;
        cbForme = new JComboBox<>(new String[]{"Comprimé", "Gélule", "Sirop", "Injection", "Pommade", "Suppositoire", "Inhalateur", "Collyre"});
        cbForme.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(cbForme, gbc);
        
        // Information supplémentaire
        JPanel infoPanel = new JPanel();
        infoPanel.setBackground(new Color(52, 152, 219, 20));
        infoPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        
        JLabel infoLabel = new JLabel("ℹ️ Information médicament");
        infoLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        infoLabel.setForeground(new Color(52, 152, 219));
        
        JLabel infoText = new JLabel("Les médicaments nécessitent une traçabilité stricte des lots et dates de péremption.");
        infoText.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        infoText.setForeground(Color.GRAY);
        
        infoPanel.add(infoLabel);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(infoText);
        
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        panel.add(infoPanel, gbc);
        
        return panel;
    }
    
    private JPanel createParapharmaciePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Type de produit parapharmacie
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createLabel("Catégorie:", true), gbc);
        gbc.gridx = 1;
        cbTypeParapharmacie = new JComboBox<>(new String[]{
            "Cosmétique", "Hygiène", "Nutrition", "Complément alimentaire", 
            "Matériel médical", "Orthopédie", "Maternité", "Dermocosmétique"
        });
        cbTypeParapharmacie.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(cbTypeParapharmacie, gbc);
        
        // Test dermatologique
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createLabel("Test dermatologique:", false), gbc);
        gbc.gridx = 1;
        chkTestDermatologique = new JCheckBox("Testé dermatologiquement");
        chkTestDermatologique.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkTestDermatologique.setBackground(Color.WHITE);
        panel.add(chkTestDermatologique, gbc);
        
        // Composition
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(createLabel("Composition:", false), gbc);
        gbc.gridx = 1;
        txtComposition = new JTextArea(3, 20);
        txtComposition.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtComposition.setBorder(createTextFieldBorder());
        txtComposition.setLineWrap(true);
        txtComposition.setWrapStyleWord(true);
        JScrollPane scrollComposition = new JScrollPane(txtComposition);
        scrollComposition.setBorder(createTextFieldBorder());
        panel.add(scrollComposition, gbc);
        
        // Information supplémentaire
        JPanel infoPanel = new JPanel();
        infoPanel.setBackground(new Color(46, 204, 113, 20));
        infoPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        
        JLabel infoLabel = new JLabel("ℹ️ Information parapharmacie");
        infoLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        infoLabel.setForeground(new Color(46, 204, 113));
        
        JLabel infoText = new JLabel("Les produits de parapharmacie ne nécessitent pas d'ordonnance.");
        infoText.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        infoText.setForeground(Color.GRAY);
        
        infoPanel.add(infoLabel);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(infoText);
        
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(infoPanel, gbc);
        
        return panel;
    }
    
    private JPanel createResumePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Panneau de résumé
        JPanel resumePanel = new JPanel();
        resumePanel.setLayout(new BoxLayout(resumePanel, BoxLayout.Y_AXIS));
        resumePanel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("📋 Résumé du produit");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        resumePanel.add(titleLabel);
        resumePanel.add(Box.createVerticalStrut(15));
        
        // Informations du produit
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Lignes d'information (seront mises à jour dynamiquement)
        JLabel[] infoLabels = new JLabel[12];
        for (int i = 0; i < infoLabels.length; i++) {
            infoLabels[i] = new JLabel(" ");
            infoLabels[i].setFont(new Font("Segoe UI", Font.PLAIN, 12));
            gbc.gridx = 0; gbc.gridy = i;
            infoPanel.add(new JLabel("•"), gbc);
            gbc.gridx = 1;
            infoPanel.add(infoLabels[i], gbc);
        }
        
        resumePanel.add(infoPanel);
        resumePanel.add(Box.createVerticalStrut(20));
        
        // Panneau des totaux
        JPanel totalPanel = new JPanel(new GridLayout(2, 2, 15, 10));
        totalPanel.setBackground(new Color(52, 152, 219, 20));
        totalPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        totalPanel.add(createLabel("Quantité totale:"));
        lblTotalStock = new JLabel("0");
        lblTotalStock.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTotalStock.setForeground(new Color(52, 152, 219));
        totalPanel.add(lblTotalStock);
        
        totalPanel.add(createLabel("Valeur totale (DNT):"));
        lblValeurStock = new JLabel("0.00 DNT");
        lblValeurStock.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblValeurStock.setForeground(new Color(46, 204, 113));
        totalPanel.add(lblValeurStock);
        
        resumePanel.add(totalPanel);
        
        // Timer pour mettre à jour le résumé
        Timer timer = new Timer(500, e -> updateResume(infoLabels));
        timer.start();
        
        panel.add(resumePanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void updateResume(JLabel[] infoLabels) {
        String type = (String) cbTypeProduit.getSelectedItem();
        int idx = 0;
        
        infoLabels[idx++].setText("Type: " + type);
        infoLabels[idx++].setText("Code: " + txtCode.getText());
        infoLabels[idx++].setText("Nom: " + txtNom.getText());
        infoLabels[idx++].setText("Fabricant: " + txtFabricant.getText());
        infoLabels[idx++].setText("Quantité: " + txtQuantite.getText());
        infoLabels[idx++].setText("Prix unitaire: " + txtPrix.getText() + " DNT");
        infoLabels[idx++].setText("Seuil alerte: " + txtSeuil.getText());
        infoLabels[idx++].setText("Expiration: " + txtDateExpiration.getText());
        
        if ("Médicament".equals(type)) {
            infoLabels[idx++].setText("Principe actif: " + txtPrincipeActif.getText());
            infoLabels[idx++].setText("Prescription: " + cbPrescription.getSelectedItem());
            infoLabels[idx++].setText("Dosage: " + txtDosage.getText() + " mg");
            infoLabels[idx++].setText("Forme: " + cbForme.getSelectedItem());
        } else {
            infoLabels[idx++].setText("Catégorie: " + cbTypeParapharmacie.getSelectedItem());
            infoLabels[idx++].setText("Test dermatologique: " + (chkTestDermatologique.isSelected() ? "Oui" : "Non"));
            infoLabels[idx++].setText("Composition: " + (txtComposition.getText().length() > 50 ? 
                txtComposition.getText().substring(0, 47) + "..." : txtComposition.getText()));
            infoLabels[idx++].setText(" ");
        }
        
        // Mettre à jour les totaux
        try {
            int quantite = Integer.parseInt(txtQuantite.getText().isEmpty() ? "0" : txtQuantite.getText());
            double prix = Double.parseDouble(txtPrix.getText().isEmpty() ? "0" : txtPrix.getText());
            lblTotalStock.setText(String.valueOf(quantite));
            lblValeurStock.setText(String.format("%.2f DNT", quantite * prix));
        } catch (NumberFormatException e) {
            lblTotalStock.setText("0");
            lblValeurStock.setText("0.00 DNT");
        }
    }
    
    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(new EmptyBorder(15, 20, 20, 20));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton btnAjouter = createButton("✅ Ajouter le produit", new Color(46, 204, 113));
        btnAjouter.addActionListener(e -> ajouterProduit());
        
        JButton btnReinitialiser = createButton("🔄 Réinitialiser", new Color(149, 165, 166));
        btnReinitialiser.addActionListener(e -> resetForm());
        
        JButton btnAnnuler = createButton("❌ Annuler", new Color(231, 76, 60));
        btnAnnuler.addActionListener(e -> dispose());
        
        buttonPanel.add(btnAjouter);
        buttonPanel.add(btnReinitialiser);
        buttonPanel.add(btnAnnuler);
        
        footer.add(buttonPanel, BorderLayout.CENTER);
        
        return footer;
    }
    
    private JButton createButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setBorder(new EmptyBorder(10, 25, 10, 25));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    private void ajouterProduit() {
        if (!validerFormulaire()) {
            return;
        }
        
        try {
            String code = txtCode.getText().trim();
            String nom = txtNom.getText().trim();
            String fabricant = txtFabricant.getText().trim();
            int quantite = Integer.parseInt(txtQuantite.getText());
            double prix = Double.parseDouble(txtPrix.getText());
            int seuil = Integer.parseInt(txtSeuil.getText());
            LocalDate dateExpiration = LocalDate.parse(txtDateExpiration.getText());
            
            // Vérification supplémentaire du code
            Produit existingProduit = stockManager.getProduit(code);
            if (existingProduit != null) {
                JOptionPane.showMessageDialog(this,
                    "❌ Le code '" + code + "' existe déjà!\n" +
                    "Produit existant: " + existingProduit.getNom(),
                    "Code dupliqué", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Produit produit;
            String type = (String) cbTypeProduit.getSelectedItem();
            
            if ("Médicament".equals(type)) {
                String principeActif = txtPrincipeActif.getText().trim();
                String prescription = (String) cbPrescription.getSelectedItem();
                double dosage = Double.parseDouble(txtDosage.getText());
                String forme = (String) cbForme.getSelectedItem();
                
                // S'assurer que les valeurs ne sont pas vides
                if (principeActif.isEmpty()) {
                    principeActif = "Non spécifié";
                }
                if (prescription == null || prescription.isEmpty()) {
                    prescription = "Libre";
                }
                if (forme == null || forme.isEmpty()) {
                    forme = "Comprimé";
                }
                
                produit = new Medicament();
                produit.setCode(code);
                produit.setNom(nom);
                produit.setFabricant(fabricant);
                produit.setQuantiteStock(quantite);
                produit.setPrixUnitaire(prix);
                produit.setDateExpiration(dateExpiration);
                produit.setSeuilAlerte(seuil);
                ((Medicament) produit).setPrincipeActif(principeActif);
                ((Medicament) produit).setPrescription(prescription);
                ((Medicament) produit).setDosage(dosage);
                ((Medicament) produit).setForme(forme);
                
                System.out.println("Ajout Médicament:");
                System.out.println("  Code: " + code);
                System.out.println("  Nom: " + nom);
                System.out.println("  Principe actif: " + principeActif);
                System.out.println("  Prescription: " + prescription);
                System.out.println("  Dosage: " + dosage);
                System.out.println("  Forme: " + forme);
                
            } else {
                String categorie = (String) cbTypeParapharmacie.getSelectedItem();
                boolean testDermo = chkTestDermatologique.isSelected();
                String composition = txtComposition.getText().trim();
                
                if (categorie == null || categorie.isEmpty()) {
                    categorie = "Cosmétique";
                }
                if (composition.isEmpty()) {
                    composition = "Non spécifié";
                }
                
                produit = new Parapharmacie();
                produit.setCode(code);
                produit.setNom(nom);
                produit.setFabricant(fabricant);
                produit.setQuantiteStock(quantite);
                produit.setPrixUnitaire(prix);
                produit.setDateExpiration(dateExpiration);
                produit.setSeuilAlerte(seuil);
                ((Parapharmacie) produit).setType(categorie);
                ((Parapharmacie) produit).setTestDermatologique(testDermo);
                ((Parapharmacie) produit).setComposition(composition);
                
                System.out.println("Ajout Parapharmacie:");
                System.out.println("  Code: " + code);
                System.out.println("  Nom: " + nom);
                System.out.println("  Catégorie: " + categorie);
                System.out.println("  Test dermatologique: " + (testDermo ? "Oui" : "Non"));
            }
            
            if (stockManager.ajouterProduit(produit)) {
                produitAjoute = true;
                JOptionPane.showMessageDialog(this,
                    String.format("""
                        ✅ Produit ajouté avec succès!
                        
                        📦 %s - %s
                        📊 Quantité: %d
                        💰 Valeur totale: %.2f DNT
                        """, code, nom, quantite, quantite * prix),
                    "Succès", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                    "❌ Erreur: Impossible d'ajouter le produit.\n" +
                    "Code: " + code + "\n" +
                    "Vérifiez que le code n'existe pas déjà.",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "❌ Erreur de format: " + e.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this,
                "❌ Date d'expiration invalide.\nFormat requis: AAAA-MM-JJ",
                "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "❌ Erreur: " + e.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean validerFormulaire() {
        boolean valide = true;
        
        // Réinitialiser les erreurs
        lblCodeError.setText("");
        lblNomError.setText("");
        lblQuantiteError.setText("");
        lblPrixError.setText("");
        lblDateError.setText("");
        
        // Valider code
        String code = txtCode.getText().trim();
        if (code.isEmpty()) {
            lblCodeError.setText("⚠️ Code requis");
            valide = false;
            txtCode.setBackground(new Color(255, 200, 200));
        } else {
            Produit existing = stockManager.getProduit(code);
            if (existing != null) {
                lblCodeError.setText("⚠️ Code '" + code + "' existe déjà pour: " + existing.getNom());
                valide = false;
                txtCode.setBackground(new Color(255, 200, 200));
            } else {
                txtCode.setBackground(Color.WHITE);
            }
        }
        
        // Valider nom
        if (txtNom.getText().trim().isEmpty()) {
            lblNomError.setText("⚠️ Nom requis");
            valide = false;
            txtNom.setBackground(new Color(255, 200, 200));
        } else {
            txtNom.setBackground(Color.WHITE);
        }
        
        // Valider quantité
        try {
            int quantite = Integer.parseInt(txtQuantite.getText());
            if (quantite <= 0) {
                lblQuantiteError.setText("⚠️ Quantité > 0");
                valide = false;
                txtQuantite.setBackground(new Color(255, 200, 200));
            } else {
                txtQuantite.setBackground(Color.WHITE);
            }
        } catch (NumberFormatException e) {
            lblQuantiteError.setText("⚠️ Nombre valide requis");
            valide = false;
            txtQuantite.setBackground(new Color(255, 200, 200));
        }
        
        // Valider prix
        try {
            double prix = Double.parseDouble(txtPrix.getText());
            if (prix <= 0) {
                lblPrixError.setText("⚠️ Prix > 0 DNT");
                valide = false;
                txtPrix.setBackground(new Color(255, 200, 200));
            } else {
                txtPrix.setBackground(Color.WHITE);
            }
        } catch (NumberFormatException e) {
            lblPrixError.setText("⚠️ Prix valide requis");
            valide = false;
            txtPrix.setBackground(new Color(255, 200, 200));
        }
        
        // Valider date
        try {
            LocalDate date = LocalDate.parse(txtDateExpiration.getText());
            if (date.isBefore(LocalDate.now())) {
                lblDateError.setText("⚠️ Date future requise");
                valide = false;
                txtDateExpiration.setBackground(new Color(255, 200, 200));
            } else {
                txtDateExpiration.setBackground(Color.WHITE);
            }
        } catch (DateTimeParseException e) {
            lblDateError.setText("⚠️ Format AAAA-MM-JJ");
            valide = false;
            txtDateExpiration.setBackground(new Color(255, 200, 200));
        }
        
        // Valider seuil
        try {
            int seuil = Integer.parseInt(txtSeuil.getText());
            if (seuil < 0) {
                JOptionPane.showMessageDialog(this, 
                    "Le seuil d'alerte doit être positif", 
                    "Erreur", JOptionPane.WARNING_MESSAGE);
                valide = false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Seuil d'alerte invalide", 
                "Erreur", JOptionPane.WARNING_MESSAGE);
            valide = false;
        }
        
        // Valider champs médicament
        if ("Médicament".equals(cbTypeProduit.getSelectedItem())) {
            if (txtPrincipeActif.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Veuillez saisir le principe actif", 
                    "Champ requis", JOptionPane.WARNING_MESSAGE);
                valide = false;
            }
            try {
                if (txtDosage.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, 
                        "Veuillez saisir le dosage", 
                        "Champ requis", JOptionPane.WARNING_MESSAGE);
                    valide = false;
                } else {
                    double dosage = Double.parseDouble(txtDosage.getText());
                    if (dosage <= 0) {
                        JOptionPane.showMessageDialog(this, 
                            "Le dosage doit être positif", 
                            "Erreur", JOptionPane.WARNING_MESSAGE);
                        valide = false;
                    }
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, 
                    "Dosage doit être un nombre", 
                    "Erreur", JOptionPane.WARNING_MESSAGE);
                valide = false;
            }
        }
        
        if (!valide) {
            StringBuilder errors = new StringBuilder("Veuillez corriger les erreurs suivantes:\n\n");
            if (!lblCodeError.getText().isEmpty()) errors.append("• ").append(lblCodeError.getText()).append("\n");
            if (!lblNomError.getText().isEmpty()) errors.append("• ").append(lblNomError.getText()).append("\n");
            if (!lblQuantiteError.getText().isEmpty()) errors.append("• ").append(lblQuantiteError.getText()).append("\n");
            if (!lblPrixError.getText().isEmpty()) errors.append("• ").append(lblPrixError.getText()).append("\n");
            if (!lblDateError.getText().isEmpty()) errors.append("• ").append(lblDateError.getText()).append("\n");
            
            JOptionPane.showMessageDialog(this, errors.toString(), "Erreurs de validation", JOptionPane.ERROR_MESSAGE);
        }
        
        return valide;
    }
    
    private void resetForm() {
        txtCode.setText(genererCodeUnique());
        txtNom.setText("");
        txtFabricant.setText("");
        txtQuantite.setText("");
        txtPrix.setText("");
        txtSeuil.setText("10");
        txtDateExpiration.setText(LocalDate.now().plusYears(2).toString());
        
        txtPrincipeActif.setText("");
        txtDosage.setText("");
        cbPrescription.setSelectedIndex(0);
        cbForme.setSelectedIndex(0);
        
        txtComposition.setText("");
        chkTestDermatologique.setSelected(false);
        cbTypeParapharmacie.setSelectedIndex(0);
        
        lblCodeError.setText("");
        lblNomError.setText("");
        lblQuantiteError.setText("");
        lblPrixError.setText("");
        lblDateError.setText("");
        
        JOptionPane.showMessageDialog(this, 
            "Formulaire réinitialisé\nNouveau code généré: " + txtCode.getText(), 
            "Réinitialisation", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void updateTabs() {
        String type = (String) cbTypeProduit.getSelectedItem();
        
        if ("Médicament".equals(type)) {
            tabbedPane.setEnabledAt(1, true);
            tabbedPane.setEnabledAt(2, false);
            if (tabbedPane.getSelectedIndex() == 2) {
                tabbedPane.setSelectedIndex(1);
            }
        } else {
            tabbedPane.setEnabledAt(1, false);
            tabbedPane.setEnabledAt(2, true);
            if (tabbedPane.getSelectedIndex() == 1) {
                tabbedPane.setSelectedIndex(2);
            }
        }
    }
    
    private void setupValidators() {
        DocumentListener validator = new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { validateField(); }
            public void insertUpdate(DocumentEvent e) { validateField(); }
            public void removeUpdate(DocumentEvent e) { validateField(); }
            private void validateField() { 
                String code = txtCode.getText().trim();
                if (!code.isEmpty() && stockManager.getProduit(code) != null) {
                    lblCodeError.setText("⚠️ Code existe déjà");
                    txtCode.setBackground(new Color(255, 200, 200));
                } else if (code.isEmpty()) {
                    lblCodeError.setText("⚠️ Requis");
                    txtCode.setBackground(new Color(255, 200, 200));
                } else {
                    lblCodeError.setText("");
                    txtCode.setBackground(Color.WHITE);
                }
                
                if (txtNom.getText().trim().isEmpty()) {
                    lblNomError.setText("⚠️ Requis");
                    txtNom.setBackground(new Color(255, 200, 200));
                } else {
                    lblNomError.setText("");
                    txtNom.setBackground(Color.WHITE);
                }
            }
        };
        
        txtCode.getDocument().addDocumentListener(validator);
        txtNom.getDocument().addDocumentListener(validator);
    }
    
    private JLabel createLabel(String text, boolean required) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        if (required) {
            label.setText("<html>" + text + " <font color='red'>*</font></html>");
        }
        return label;
    }
    
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return label;
    }
    
    private JLabel createErrorLabel() {
        JLabel label = new JLabel();
        label.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label.setForeground(Color.RED);
        return label;
    }
    
    private Border createTextFieldBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        );
    }
    
    public boolean isProduitAjoute() {
        return produitAjoute;
    }
}