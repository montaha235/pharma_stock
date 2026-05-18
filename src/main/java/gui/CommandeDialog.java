package gui;

import model.*;
import service.StockManager;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CommandeDialog extends JDialog {
    
    private JTextField txtCode, txtNom, txtQuantite, txtPrix, txtFabricant;
    private JComboBox<String> cbTypeProduit;
    private JLabel lblTotal, lblCodeError;
    private boolean commandeEffectuee = false;
    private StockManager stockManager;
    
    // Champs spécifiques
    private JTextField txtPrincipeActif, txtDosage;
    private JComboBox<String> cbPrescription, cbForme;
    private JComboBox<String> cbCategorie;
    private JCheckBox chkTestDermo;
    private JTextArea txtComposition;
    
    // Panneaux pour CardLayout
    private JPanel cardPanel;
    private JPanel medicamentPanel;
    private JPanel parapharmaciePanel;
    
    public CommandeDialog(JFrame parent) {
        super(parent, "📦 Commande Fournisseur", true);
        this.stockManager = StockManager.getInstance();
        initUI();
    }
    
    private void initUI() {
        setSize(700, 650);
        setLocationRelativeTo(getParent());
        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout());
        
        // Header
        JPanel header = new JPanel();
        header.setBackground(new Color(52, 152, 219));
        header.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("📦 Passer une Commande Fournisseur");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        header.add(titleLabel);
        
        add(header, BorderLayout.NORTH);
        
        // Panneau de formulaire principal
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Formulaire avec GridBagLayout
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Type de produit
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(createLabel("Type de produit:", true), gbc);
        gbc.gridx = 1;
        cbTypeProduit = new JComboBox<>(new String[]{"Médicament", "Parapharmacie"});
        cbTypeProduit.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cbTypeProduit.addActionListener(e -> updateFields());
        formPanel.add(cbTypeProduit, gbc);
        
        // Code produit
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(createLabel("Code produit *:", true), gbc);
        gbc.gridx = 1;
        JPanel codePanel = new JPanel(new BorderLayout(5, 0));
        codePanel.setBackground(Color.WHITE);
        txtCode = new JTextField();
        txtCode.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtCode.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { verifierCode(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { verifierCode(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { verifierCode(); }
        });
        codePanel.add(txtCode, BorderLayout.CENTER);
        
        JButton btnVerifier = new JButton("✓");
        btnVerifier.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnVerifier.setBackground(new Color(52, 152, 219));
        btnVerifier.setForeground(Color.WHITE);
        btnVerifier.setPreferredSize(new Dimension(40, 30));
        btnVerifier.addActionListener(e -> verifierCode());
        codePanel.add(btnVerifier, BorderLayout.EAST);
        
        formPanel.add(codePanel, gbc);
        gbc.gridx = 2;
        lblCodeError = createErrorLabel();
        formPanel.add(lblCodeError, gbc);
        
        // Nom
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(createLabel("Nom du produit *:", true), gbc);
        gbc.gridx = 1;
        txtNom = new JTextField();
        txtNom.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        formPanel.add(txtNom, gbc);
        
        // Fabricant
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(createLabel("Fabricant:", false), gbc);
        gbc.gridx = 1;
        txtFabricant = new JTextField();
        txtFabricant.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        formPanel.add(txtFabricant, gbc);
        
        // Quantité
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(createLabel("Quantité *:", true), gbc);
        gbc.gridx = 1;
        txtQuantite = new JTextField();
        txtQuantite.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtQuantite.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { calculerTotal(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { calculerTotal(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { calculerTotal(); }
        });
        formPanel.add(txtQuantite, gbc);
        
        // Prix unitaire
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(createLabel("Prix unitaire (DNT) *:", true), gbc);
        gbc.gridx = 1;
        txtPrix = new JTextField();
        txtPrix.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtPrix.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { calculerTotal(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { calculerTotal(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { calculerTotal(); }
        });
        formPanel.add(txtPrix, gbc);
        
        // Total
        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(createLabel("Total:", false), gbc);
        gbc.gridx = 1;
        lblTotal = new JLabel("0.00 DNT");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotal.setForeground(new Color(46, 204, 113));
        formPanel.add(lblTotal, gbc);
        
        mainPanel.add(formPanel, BorderLayout.NORTH);
        
        // Panneau des champs spécifiques avec CardLayout
        cardPanel = new JPanel(new CardLayout());
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "Détails spécifiques"
        ));
        
        // Créer les panneaux
        medicamentPanel = createMedicamentPanel();
        parapharmaciePanel = createParapharmaciePanel();
        
        cardPanel.add(medicamentPanel, "Médicament");
        cardPanel.add(parapharmaciePanel, "Parapharmacie");
        
        mainPanel.add(cardPanel, BorderLayout.CENTER);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // Footer avec boutons
        JPanel footer = createFooter();
        add(footer, BorderLayout.SOUTH);
        
        // Initialiser
        genererCodeUnique();
        updateFields();
    }
    
    private void genererCodeUnique() {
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
        
        txtCode.setText(code);
    }
    
    private void verifierCode() {
        String code = txtCode.getText().trim();
        if (code.isEmpty()) {
            lblCodeError.setText("");
            return;
        }
        
        Produit existing = stockManager.getProduit(code);
        if (existing != null) {
            lblCodeError.setText("⚠️ Code existe déjà!");
            lblCodeError.setForeground(Color.RED);
            txtCode.setBackground(new Color(255, 200, 200));
        } else {
            lblCodeError.setText("✓ Code disponible");
            lblCodeError.setForeground(new Color(46, 204, 113));
            txtCode.setBackground(Color.WHITE);
        }
    }
    
    private JPanel createMedicamentPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createLabel("Principe actif:", true), gbc);
        gbc.gridx = 1;
        txtPrincipeActif = new JTextField(20);
        txtPrincipeActif.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(txtPrincipeActif, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createLabel("Prescription:", true), gbc);
        gbc.gridx = 1;
        cbPrescription = new JComboBox<>(new String[]{"Libre", "Ordonnance simple", "Ordonnance sécurisée", "Liste I", "Liste II", "Stupéfiant"});
        cbPrescription.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(cbPrescription, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(createLabel("Dosage (mg):", true), gbc);
        gbc.gridx = 1;
        txtDosage = new JTextField(20);
        txtDosage.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(txtDosage, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(createLabel("Forme:", true), gbc);
        gbc.gridx = 1;
        cbForme = new JComboBox<>(new String[]{"Comprimé", "Gélule", "Sirop", "Injection", "Pommade", "Suppositoire", "Inhalateur", "Collyre"});
        cbForme.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(cbForme, gbc);
        
        return panel;
    }
    
    private JPanel createParapharmaciePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createLabel("Catégorie:", true), gbc);
        gbc.gridx = 1;
        cbCategorie = new JComboBox<>(new String[]{"Cosmétique", "Hygiène", "Nutrition", "Complément alimentaire", "Matériel médical", "Orthopédie", "Maternité", "Dermocosmétique"});
        cbCategorie.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(cbCategorie, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createLabel("Test dermatologique:", false), gbc);
        gbc.gridx = 1;
        chkTestDermo = new JCheckBox("Testé dermatologiquement");
        chkTestDermo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkTestDermo.setBackground(Color.WHITE);
        panel.add(chkTestDermo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(createLabel("Composition:", false), gbc);
        gbc.gridx = 1;
        txtComposition = new JTextArea(3, 20);
        txtComposition.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtComposition.setLineWrap(true);
        txtComposition.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(txtComposition);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        panel.add(scroll, gbc);
        
        return panel;
    }
    
    private void updateFields() {
        String type = (String) cbTypeProduit.getSelectedItem();
        CardLayout cl = (CardLayout) cardPanel.getLayout();
        cl.show(cardPanel, type);
        
        // Générer un nouveau code unique
        genererCodeUnique();
    }
    
    private void calculerTotal() {
        try {
            int quantite = Integer.parseInt(txtQuantite.getText().isEmpty() ? "0" : txtQuantite.getText());
            double prix = Double.parseDouble(txtPrix.getText().isEmpty() ? "0" : txtPrix.getText());
            double total = quantite * prix;
            lblTotal.setText(String.format("%.2f DNT", total));
        } catch (NumberFormatException e) {
            lblTotal.setText("0.00 DNT");
        }
    }
    
    private JPanel createFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        footer.setBackground(Color.WHITE);
        footer.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JButton btnCommander = new JButton("✅ Passer la commande");
        btnCommander.setBackground(new Color(46, 204, 113));
        btnCommander.setForeground(Color.WHITE);
        btnCommander.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCommander.setBorder(new EmptyBorder(10, 25, 10, 25));
        btnCommander.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCommander.addActionListener(e -> passerCommande());
        
        JButton btnAnnuler = new JButton("❌ Annuler");
        btnAnnuler.setBackground(new Color(149, 165, 166));
        btnAnnuler.setForeground(Color.WHITE);
        btnAnnuler.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAnnuler.setBorder(new EmptyBorder(10, 25, 10, 25));
        btnAnnuler.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAnnuler.addActionListener(e -> dispose());
        
        footer.add(btnCommander);
        footer.add(btnAnnuler);
        
        return footer;
    }
    
    private void passerCommande() {
        // Vérifier les champs obligatoires
        if (txtCode.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez saisir un code produit", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Vérifier que le code n'existe pas déjà
        if (stockManager.getProduit(txtCode.getText().trim()) != null) {
            JOptionPane.showMessageDialog(this, 
                "❌ Le code '" + txtCode.getText().trim() + "' existe déjà!\n" +
                "Veuillez modifier le code.", 
                "Code dupliqué", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (txtNom.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez saisir le nom du produit", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            String code = txtCode.getText().trim();
            String nom = txtNom.getText().trim();
            String fabricant = txtFabricant.getText().trim();
            int quantite = Integer.parseInt(txtQuantite.getText());
            double prix = Double.parseDouble(txtPrix.getText());
            int seuil = 10;
            LocalDate dateExpiration = LocalDate.now().plusYears(2);
            
            Produit produit;
            String type = (String) cbTypeProduit.getSelectedItem();
            
            if ("Médicament".equals(type)) {
                String principeActif = txtPrincipeActif.getText().trim();
                String prescription = (String) cbPrescription.getSelectedItem();
                double dosage = Double.parseDouble(txtDosage.getText());
                String forme = (String) cbForme.getSelectedItem();
                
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
            } else {
                String categorie = (String) cbCategorie.getSelectedItem();
                boolean testDermo = chkTestDermo.isSelected();
                String composition = txtComposition.getText().trim();
                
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
            }
            
            if (stockManager.ajouterProduit(produit)) {
                commandeEffectuee = true;
                double total = quantite * prix;
                JOptionPane.showMessageDialog(this,
                    String.format("""
                        ✅ Commande passée avec succès!
                        
                        📦 %s - %s
                        📊 Quantité: %d
                        💰 Montant total: %.2f DNT
                        
                        Le produit a été ajouté au stock.
                        """, code, nom, quantite, total),
                    "Succès", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                    "❌ Erreur lors de l'ajout du produit.\nVeuillez réessayer.",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "❌ Erreur de format: Vérifiez la quantité, le prix et le dosage.",
                "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "❌ Erreur: " + e.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private JLabel createLabel(String text, boolean required) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        if (required) {
            label.setText("<html>" + text + " <font color='red'>*</font></html>");
        }
        return label;
    }
    
    private JLabel createErrorLabel() {
        JLabel label = new JLabel();
        label.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        return label;
    }
    
    public boolean isCommandeEffectuee() {
        return commandeEffectuee;
    }
}