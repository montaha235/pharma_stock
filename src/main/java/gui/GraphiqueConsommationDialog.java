package gui;

import model.Produit;
import service.StockManager;
import utils.LogManager;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.time.Day;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GraphiqueConsommationDialog extends JDialog {
    
    private StockManager stockManager;
    private JTabbedPane tabbedPane;
    private JComboBox<String> moisCombo, produitCombo;
    private JLabel lblStats;
    private Map<String, Map<String, Integer>> ventesParMois;
    
    // Couleurs professionnelles
    private static final Color[] CHART_COLORS = {
        new Color(41, 128, 185), new Color(46, 204, 113), new Color(231, 76, 60),
        new Color(241, 196, 15), new Color(155, 89, 182), new Color(52, 73, 94),
        new Color(230, 126, 34), new Color(26, 188, 156)
    };
    
    public GraphiqueConsommationDialog(JFrame parent) {
        super(parent, "📊 Analyse de Consommation - Pharmacie", true);
        this.stockManager = StockManager.getInstance();
        this.ventesParMois = new LinkedHashMap<>();
        chargerDonneesVentes();
        initUI();
    }
    
    private void chargerDonneesVentes() {
        try {
            // Créer le dossier logs s'il n'existe pas
            File logDir = new File("logs");
            if (!logDir.exists()) {
                logDir.mkdirs();
            }
            
            File logFile = new File("logs/ventes.log");
            if (!logFile.exists()) {
                System.out.println("Fichier de log non trouvé: " + logFile.getAbsolutePath());
                return;
            }
            
            BufferedReader reader = new BufferedReader(new FileReader(logFile));
            String line;
            Pattern pattern = Pattern.compile("\\[(\\d{4}-\\d{2}-\\d{2})T.*\\] VENTE - Produit: ([^,]+), Quantité: (\\d+)");
            
            while ((line = reader.readLine()) != null) {
                Matcher matcher = pattern.matcher(line);
                if (matcher.find()) {
                    String date = matcher.group(1);
                    String produit = matcher.group(2);
                    int quantite = Integer.parseInt(matcher.group(3));
                    
                    String mois = date.substring(0, 7);
                    ventesParMois.putIfAbsent(mois, new HashMap<>());
                    ventesParMois.get(mois).put(produit, 
                        ventesParMois.get(mois).getOrDefault(produit, 0) + quantite);
                }
            }
            reader.close();
        } catch (Exception e) {
            System.out.println("Aucune donnée de vente disponible: " + e.getMessage());
        }
    }
    
    private void initUI() {
        setSize(1000, 700);
        setLocationRelativeTo(getParent());
        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout());
        
        add(createHeader(), BorderLayout.NORTH);
        
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        tabbedPane.addTab("📊 Consommation Mensuelle", createMonthlyChart());
        tabbedPane.addTab("🥧 Top Produits", createTopProductsChart());
        tabbedPane.addTab("📈 Évolution Temporelle", createTimeSeriesChart());
        tabbedPane.addTab("🏆 Classement", createRankingPanel());
        tabbedPane.addTab("📋 Détail Ventes", createDetailPanel());
        
        add(tabbedPane, BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);
    }
    
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(41, 128, 185));
        header.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("📊 Tableau de Bord - Consommation");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel subtitleLabel = new JLabel("Analyse des ventes et tendances de consommation");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(200, 200, 200));
        
        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(subtitleLabel);
        
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        controlPanel.setOpaque(false);
        controlPanel.add(new JLabel("Période: "));
        moisCombo = new JComboBox<>();
        moisCombo.addItem("Tous les mois");
        for (String mois : ventesParMois.keySet()) {
            moisCombo.addItem(mois);
        }
        moisCombo.addActionListener(e -> updateCharts());
        controlPanel.add(moisCombo);
        
        header.add(textPanel, BorderLayout.WEST);
        header.add(controlPanel, BorderLayout.EAST);
        
        return header;
    }
    
    private JPanel createMonthlyChart() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        Map<String, Integer> ventesParMoisTotal = new TreeMap<>();
        
        for (Map.Entry<String, Map<String, Integer>> entry : ventesParMois.entrySet()) {
            int total = entry.getValue().values().stream().mapToInt(Integer::intValue).sum();
            ventesParMoisTotal.put(entry.getKey(), total);
        }
        
        for (Map.Entry<String, Integer> entry : ventesParMoisTotal.entrySet()) {
            dataset.addValue(entry.getValue(), "Ventes", entry.getKey());
        }
        
        JFreeChart chart = ChartFactory.createBarChart(
            "Consommation Mensuelle", "Mois", "Quantité vendue",
            dataset, PlotOrientation.VERTICAL, true, true, false
        );
        
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        CategoryPlot plot = (CategoryPlot) chart.getPlot();
        plot.setBackgroundPaint(new Color(245, 245, 245));
        plot.setDomainGridlinePaint(Color.WHITE);
        plot.setRangeGridlinePaint(new Color(200, 200, 200));
        
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(41, 128, 185));
        renderer.setShadowVisible(false);
        renderer.setMaximumBarWidth(0.08);
        
        CategoryAxis domainAxis = plot.getDomainAxis();
        domainAxis.setTickLabelFont(new Font("Segoe UI", Font.PLAIN, 11));
        
        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
        rangeAxis.setTickLabelFont(new Font("Segoe UI", Font.PLAIN, 11));
        
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(800, 400));
        chartPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        
        panel.add(chartPanel, BorderLayout.CENTER);
        panel.add(createStatsPanel(ventesParMoisTotal), BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createTopProductsChart() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        Map<String, Integer> ventesParProduit = new HashMap<>();
        for (Map<String, Integer> moisVentes : ventesParMois.values()) {
            for (Map.Entry<String, Integer> entry : moisVentes.entrySet()) {
                ventesParProduit.put(entry.getKey(), 
                    ventesParProduit.getOrDefault(entry.getKey(), 0) + entry.getValue());
            }
        }
        
        List<Map.Entry<String, Integer>> topProducts = new ArrayList<>(ventesParProduit.entrySet());
        topProducts.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        if (topProducts.size() > 10) {
            topProducts = topProducts.subList(0, 10);
        }
        
        DefaultPieDataset dataset = new DefaultPieDataset();
        for (Map.Entry<String, Integer> entry : topProducts) {
            dataset.setValue(entry.getKey(), entry.getValue());
        }
        
        JFreeChart chart = ChartFactory.createPieChart(
            "Top 10 Produits les plus vendus", dataset, true, true, false
        );
        
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setLabelFont(new Font("Segoe UI", Font.PLAIN, 11));
        plot.setLabelGenerator(new StandardPieSectionLabelGenerator("{0} = {1} ({2})"));
        
        for (int i = 0; i < topProducts.size(); i++) {
            plot.setSectionPaint(topProducts.get(i).getKey(), CHART_COLORS[i % CHART_COLORS.length]);
        }
        
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(600, 450));
        
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(Color.WHITE);
        wrapper.add(chartPanel);
        
        panel.add(wrapper, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createTimeSeriesChart() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controlPanel.setBackground(Color.WHITE);
        controlPanel.add(new JLabel("Produit:"));
        
        produitCombo = new JComboBox<>();
        produitCombo.addItem("Tous les produits");
        
        Set<String> allProducts = new HashSet<>();
        for (Map<String, Integer> moisVentes : ventesParMois.values()) {
            allProducts.addAll(moisVentes.keySet());
        }
        for (String produit : allProducts) {
            produitCombo.addItem(produit);
        }
        produitCombo.addActionListener(e -> updateTimeSeriesChart(panel));
        controlPanel.add(produitCombo);
        
        JPanel chartContainer = new JPanel(new BorderLayout());
        chartContainer.setBackground(Color.WHITE);
        
        panel.add(controlPanel, BorderLayout.NORTH);
        panel.add(chartContainer, BorderLayout.CENTER);
        panel.putClientProperty("chartContainer", chartContainer);
        
        updateTimeSeriesChart(panel);
        
        return panel;
    }
    
    private void updateTimeSeriesChart(JPanel panel) {
        JPanel chartContainer = (JPanel) panel.getClientProperty("chartContainer");
        if (chartContainer == null) return;
        
        chartContainer.removeAll();
        
        String selectedProduct = (String) produitCombo.getSelectedItem();
        TimeSeries series = new TimeSeries("Ventes");
        TreeMap<LocalDate, Integer> ventesParDate = new TreeMap<>();
        
        try {
            File logFile = new File("logs/ventes.log");
            if (logFile.exists()) {
                BufferedReader reader = new BufferedReader(new FileReader(logFile));
                String line;
                Pattern pattern = Pattern.compile("\\[(\\d{4}-\\d{2}-\\d{2})T.*\\] VENTE - Produit: ([^,]+), Quantité: (\\d+)");
                
                while ((line = reader.readLine()) != null) {
                    Matcher matcher = pattern.matcher(line);
                    if (matcher.find()) {
                        String dateStr = matcher.group(1);
                        String produit = matcher.group(2);
                        int quantite = Integer.parseInt(matcher.group(3));
                        
                        if (selectedProduct.equals("Tous les produits") || produit.equals(selectedProduct)) {
                            LocalDate date = LocalDate.parse(dateStr);
                            ventesParDate.put(date, ventesParDate.getOrDefault(date, 0) + quantite);
                        }
                    }
                }
                reader.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        for (Map.Entry<LocalDate, Integer> entry : ventesParDate.entrySet()) {
            series.add(new Day(entry.getKey().getDayOfMonth(), 
                               entry.getKey().getMonthValue(), 
                               entry.getKey().getYear()), 
                       entry.getValue());
        }
        
        TimeSeriesCollection dataset = new TimeSeriesCollection();
        dataset.addSeries(series);
        
        JFreeChart chart = ChartFactory.createTimeSeriesChart(
            "Évolution des ventes - " + selectedProduct, "Date", "Quantité vendue",
            dataset, true, true, false
        );
        
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(800, 400));
        
        chartContainer.add(chartPanel, BorderLayout.CENTER);
        chartContainer.revalidate();
        chartContainer.repaint();
    }
    
    private JPanel createRankingPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        Map<String, Integer> ventesParProduit = new HashMap<>();
        for (Map<String, Integer> moisVentes : ventesParMois.values()) {
            for (Map.Entry<String, Integer> entry : moisVentes.entrySet()) {
                ventesParProduit.put(entry.getKey(), 
                    ventesParProduit.getOrDefault(entry.getKey(), 0) + entry.getValue());
            }
        }
        
        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(ventesParProduit.entrySet());
        sorted.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        
        String[] columns = {"Rang", "Produit", "Quantité vendue", "Pourcentage", "Tendance"};
        Object[][] data = new Object[sorted.size()][5];
        int total = sorted.stream().mapToInt(Map.Entry::getValue).sum();
        
        for (int i = 0; i < sorted.size(); i++) {
            Map.Entry<String, Integer> entry = sorted.get(i);
            double pourcentage = total > 0 ? (entry.getValue() * 100.0) / total : 0;
            
            data[i][0] = i + 1;
            data[i][1] = entry.getKey();
            data[i][2] = entry.getValue();
            data[i][3] = String.format("%.1f%%", pourcentage);
            data[i][4] = getTendance(entry.getKey());
        }
        
        JTable table = new JTable(data, columns);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(41, 128, 185));
        table.getTableHeader().setForeground(Color.WHITE);
        
        // Colorer les rangs
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, 
                    isSelected, hasFocus, row, column);
                
                if (!isSelected) {
                    if (row == 0) {
                        c.setBackground(new Color(255, 215, 0, 50));
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else if (row == 1) {
                        c.setBackground(new Color(192, 192, 192, 50));
                    } else if (row == 2) {
                        c.setBackground(new Color(205, 127, 50, 50));
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                }
                return c;
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createDetailPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        String[] columns = {"Mois", "Produit", "Quantité", "CA (DNT)", "% du mois"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        
        for (Map.Entry<String, Map<String, Integer>> moisEntry : ventesParMois.entrySet()) {
            String mois = moisEntry.getKey();
            int totalMois = moisEntry.getValue().values().stream().mapToInt(Integer::intValue).sum();
            
            for (Map.Entry<String, Integer> produitEntry : moisEntry.getValue().entrySet()) {
                String produit = produitEntry.getKey();
                int quantite = produitEntry.getValue();
                double prix = getPrixProduit(produit);
                double ca = quantite * prix;
                double pourcentage = totalMois > 0 ? (quantite * 100.0) / totalMois : 0;
                
                model.addRow(new Object[]{
                    mois, produit, quantite, 
                    String.format("%.2f", ca), 
                    String.format("%.1f%%", pourcentage)
                });
            }
        }
        
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(41, 128, 185));
        table.getTableHeader().setForeground(Color.WHITE);
        
        // Alternance des couleurs
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, 
                    isSelected, hasFocus, row, column);
                
                if (!isSelected) {
                    if (row % 2 == 0) {
                        c.setBackground(new Color(245, 245, 245));
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                }
                return c;
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Bouton export
        JButton btnExport = new JButton("📊 Exporter les données");
        btnExport.setBackground(new Color(46, 204, 113));
        btnExport.setForeground(Color.WHITE);
        btnExport.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnExport.setBorder(new EmptyBorder(10, 20, 10, 20));
        btnExport.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExport.addActionListener(e -> exporterDonnees(model));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(btnExport);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createStatsPanel(Map<String, Integer> ventesParMoisTotal) {
        JPanel panel = new JPanel(new GridLayout(1, 4, 10, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 0, 0, 0));
        
        int totalVentes = ventesParMoisTotal.values().stream().mapToInt(Integer::intValue).sum();
        double moyenne = ventesParMoisTotal.isEmpty() ? 0 : totalVentes / (double) ventesParMoisTotal.size();
        int maxVentes = ventesParMoisTotal.values().stream().max(Integer::compareTo).orElse(0);
        int minVentes = ventesParMoisTotal.values().stream().min(Integer::compareTo).orElse(0);
        
        panel.add(createStatCard("📦", "Total Ventes", String.valueOf(totalVentes), new Color(41, 128, 185)));
        panel.add(createStatCard("📊", "Moyenne/Mois", String.format("%.0f", moyenne), new Color(46, 204, 113)));
        panel.add(createStatCard("📈", "Meilleur Mois", String.valueOf(maxVentes), new Color(241, 196, 15)));
        panel.add(createStatCard("📉", "Pire Mois", String.valueOf(minVentes), new Color(231, 76, 60)));
        
        return panel;
    }
    
    private JPanel createStatCard(String icon, String label, String value, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(color);
        card.setBorder(new EmptyBorder(10, 15, 10, 15));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);
        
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
    
    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(new Color(52, 73, 94));
        footer.setBorder(new EmptyBorder(10, 15, 10, 15));
        
        lblStats = new JLabel("📊 Données mises à jour en temps réel");
        lblStats.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblStats.setForeground(Color.WHITE);
        
        LocalDateTime now = LocalDateTime.now();
        JLabel updateLabel = new JLabel("Dernière mise à jour: " + 
            now.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        updateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        updateLabel.setForeground(new Color(200, 200, 200));
        
        footer.add(lblStats, BorderLayout.WEST);
        footer.add(updateLabel, BorderLayout.EAST);
        
        return footer;
    }
    
    private void updateCharts() {
        tabbedPane.removeAll();
        tabbedPane.addTab("📊 Consommation Mensuelle", createMonthlyChart());
        tabbedPane.addTab("🥧 Top Produits", createTopProductsChart());
        tabbedPane.addTab("📈 Évolution Temporelle", createTimeSeriesChart());
        tabbedPane.addTab("🏆 Classement", createRankingPanel());
        tabbedPane.addTab("📋 Détail Ventes", createDetailPanel());
        tabbedPane.setSelectedIndex(0);
    }
    
    private String getTendance(String produit) {
        List<Integer> ventes = new ArrayList<>();
        for (Map<String, Integer> moisVentes : ventesParMois.values()) {
            ventes.add(moisVentes.getOrDefault(produit, 0));
        }
        
        if (ventes.size() < 2) return "📊 Stable";
        
        int dernier = ventes.get(ventes.size() - 1);
        int avantDernier = ventes.get(ventes.size() - 2);
        
        if (dernier > avantDernier) return "📈 En hausse";
        if (dernier < avantDernier) return "📉 En baisse";
        return "➡️ Stable";
    }
    
    private double getPrixProduit(String nomProduit) {
        for (Produit p : stockManager.getAllProduits()) {
            if (p.getNom() != null && p.getNom().equals(nomProduit)) {
                return p.getPrixUnitaire();
            }
        }
        return 10.0;
    }
    
    private void exporterDonnees(DefaultTableModel model) {
        try {
            new File("rapports").mkdirs();
            String fileName = "rapports/ventes_details_" + 
                LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".csv";
            
            java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter(fileName));
            
            for (int i = 0; i < model.getColumnCount(); i++) {
                writer.print(model.getColumnName(i));
                if (i < model.getColumnCount() - 1) writer.print(",");
            }
            writer.println();
            
            for (int i = 0; i < model.getRowCount(); i++) {
                for (int j = 0; j < model.getColumnCount(); j++) {
                    writer.print(model.getValueAt(i, j));
                    if (j < model.getColumnCount() - 1) writer.print(",");
                }
                writer.println();
            }
            
            writer.close();
            
            JOptionPane.showMessageDialog(this,
                "✅ Données exportées avec succès!\n📁 Fichier: " + fileName,
                "Export réussi", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "❌ Erreur lors de l'export: " + e.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}