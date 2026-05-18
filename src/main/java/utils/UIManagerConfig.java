package utils;

import javax.swing.*;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;
import java.awt.*;

public class UIManagerConfig {
    
    public static void setupModernLookAndFeel() {
        try {
            // Utiliser Nimbus comme base
            UIManager.setLookAndFeel(new NimbusLookAndFeel());
            
            // Personnalisation complète de l'UI
            customizeUIManager();
            
        } catch (Exception e) {
            System.err.println("Erreur lors du chargement du Look and Feel: " + e.getMessage());
            // Fallback vers le look and feel système
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }
    
    private static void customizeUIManager() {
        // Couleurs principales
        Color PRIMARY_COLOR = new Color(41, 128, 185);
        Color SUCCESS_COLOR = new Color(46, 204, 113);
        Color DANGER_COLOR = new Color(231, 76, 60);
        Color WARNING_COLOR = new Color(241, 196, 15);
        Color BACKGROUND_COLOR = new Color(236, 240, 241);
        Color HEADER_COLOR = new Color(52, 73, 94);
        Color TEXT_COLOR = new Color(44, 62, 80);
        
        // Polices
        Font mainFont = new Font("Segoe UI", Font.PLAIN, 12);
        Font boldFont = new Font("Segoe UI", Font.BOLD, 12);
        Font headerFont = new Font("Segoe UI", Font.BOLD, 14);
        
        // Configuration des composants
        
        // Frame
        UIManager.put("Frame.background", BACKGROUND_COLOR);
        
        // Panel
        UIManager.put("Panel.background", BACKGROUND_COLOR);
        UIManager.put("Panel.font", mainFont);
        
        // Label
        UIManager.put("Label.font", mainFont);
        UIManager.put("Label.foreground", TEXT_COLOR);
        
        // Button
        UIManager.put("Button.font", boldFont);
        UIManager.put("Button.background", PRIMARY_COLOR);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.select", PRIMARY_COLOR.darker());
        UIManager.put("Button.focus", new ColorUIResource(PRIMARY_COLOR));
        
        // TextField
        UIManager.put("TextField.font", mainFont);
        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("TextField.foreground", TEXT_COLOR);
        UIManager.put("TextField.caretForeground", PRIMARY_COLOR);
        UIManager.put("TextField.selectionBackground", new ColorUIResource(PRIMARY_COLOR));
        UIManager.put("TextField.selectionForeground", Color.WHITE);
        
        // TextArea
        UIManager.put("TextArea.font", mainFont);
        UIManager.put("TextArea.background", Color.WHITE);
        UIManager.put("TextArea.foreground", TEXT_COLOR);
        
        // ComboBox
        UIManager.put("ComboBox.font", mainFont);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.foreground", TEXT_COLOR);
        UIManager.put("ComboBox.selectionBackground", PRIMARY_COLOR);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        
        // List
        UIManager.put("List.font", mainFont);
        UIManager.put("List.background", Color.WHITE);
        UIManager.put("List.foreground", TEXT_COLOR);
        UIManager.put("List.selectionBackground", PRIMARY_COLOR);
        UIManager.put("List.selectionForeground", Color.WHITE);
        
        // Table
        UIManager.put("Table.font", mainFont);
        UIManager.put("Table.foreground", TEXT_COLOR);
        UIManager.put("Table.background", Color.WHITE);
        UIManager.put("Table.selectionBackground", new ColorUIResource(PRIMARY_COLOR));
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("Table.gridColor", new ColorUIResource(200, 200, 200));
        UIManager.put("TableHeader.font", boldFont);
        UIManager.put("TableHeader.background", HEADER_COLOR);
        UIManager.put("TableHeader.foreground", Color.WHITE);
        
        // ScrollPane
        UIManager.put("ScrollPane.background", BACKGROUND_COLOR);
        UIManager.put("ScrollPane.font", mainFont);
        
        // TabbedPane
        UIManager.put("TabbedPane.font", boldFont);
        UIManager.put("TabbedPane.background", BACKGROUND_COLOR);
        UIManager.put("TabbedPane.foreground", TEXT_COLOR);
        UIManager.put("TabbedPane.selected", PRIMARY_COLOR);
        UIManager.put("TabbedPane.contentAreaColor", Color.WHITE);
        
        // Dialog
        UIManager.put("Dialog.background", Color.WHITE);
        UIManager.put("Dialog.font", mainFont);
        
        // OptionPane
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("OptionPane.font", mainFont);
        UIManager.put("OptionPane.messageFont", mainFont);
        UIManager.put("OptionPane.buttonFont", boldFont);
        
        // ToolTip
        UIManager.put("ToolTip.background", new ColorUIResource(255, 255, 220));
        UIManager.put("ToolTip.foreground", TEXT_COLOR);
        UIManager.put("ToolTip.font", mainFont);
        
        // ProgressBar
        UIManager.put("ProgressBar.background", Color.WHITE);
        UIManager.put("ProgressBar.foreground", SUCCESS_COLOR);
        UIManager.put("ProgressBar.selectionForeground", Color.WHITE);
        UIManager.put("ProgressBar.selectionBackground", Color.WHITE);
        
        // Slider
        UIManager.put("Slider.thumb", PRIMARY_COLOR);
        UIManager.put("Slider.trackColor", new ColorUIResource(200, 200, 200));
        
        // CheckBox
        UIManager.put("CheckBox.font", mainFont);
        UIManager.put("CheckBox.foreground", TEXT_COLOR);
        UIManager.put("CheckBox.background", Color.WHITE);
        
        // RadioButton
        UIManager.put("RadioButton.font", mainFont);
        UIManager.put("RadioButton.foreground", TEXT_COLOR);
        UIManager.put("RadioButton.background", Color.WHITE);
        
        // TitledBorder
        UIManager.put("TitledBorder.font", boldFont);
        UIManager.put("TitledBorder.titleColor", TEXT_COLOR);
        
        // Menu
        UIManager.put("Menu.font", mainFont);
        UIManager.put("Menu.foreground", TEXT_COLOR);
        UIManager.put("MenuBar.font", boldFont);
        UIManager.put("MenuItem.font", mainFont);
        UIManager.put("MenuItem.foreground", TEXT_COLOR);
        UIManager.put("MenuItem.selectionBackground", PRIMARY_COLOR);
        UIManager.put("MenuItem.selectionForeground", Color.WHITE);
        
        // PopupMenu
        UIManager.put("PopupMenu.background", Color.WHITE);
        UIManager.put("PopupMenu.border", BorderFactory.createLineBorder(new Color(200, 200, 200)));
        
        // Spinner
        UIManager.put("Spinner.font", mainFont);
        UIManager.put("Spinner.background", Color.WHITE);
        
        // FormattedTextField
        UIManager.put("FormattedTextField.font", mainFont);
        UIManager.put("FormattedTextField.background", Color.WHITE);
        
        // PasswordField
        UIManager.put("PasswordField.font", mainFont);
        UIManager.put("PasswordField.background", Color.WHITE);
        
        // EditorPane
        UIManager.put("EditorPane.font", mainFont);
        UIManager.put("EditorPane.background", Color.WHITE);
        
        // Tree
        UIManager.put("Tree.font", mainFont);
        UIManager.put("Tree.background", Color.WHITE);
        UIManager.put("Tree.selectionBackground", PRIMARY_COLOR);
        UIManager.put("Tree.selectionForeground", Color.WHITE);
        
        // ToolBar
        UIManager.put("ToolBar.background", BACKGROUND_COLOR);
        UIManager.put("ToolBar.font", mainFont);
        
        // Separator
        UIManager.put("Separator.background", new ColorUIResource(200, 200, 200));
        UIManager.put("Separator.foreground", new ColorUIResource(200, 200, 200));
    }
    
    // Méthode utilitaire pour définir la police par défaut
    public static void setDefaultFont(Font font) {
        java.util.Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = UIManager.get(key);
            if (value instanceof FontUIResource) {
                UIManager.put(key, new FontUIResource(font));
            }
        }
    }
    
    // Méthode pour définir un thème personnalisé
    public static void setCustomTheme(Color primaryColor, Color secondaryColor, Color backgroundColor) {
        UIManager.put("control", backgroundColor);
        UIManager.put("info", primaryColor);
        UIManager.put("nimbusBase", primaryColor);
        UIManager.put("nimbusBlueGrey", secondaryColor);
        UIManager.put("nimbusSelectionBackground", new ColorUIResource(primaryColor));
    }
}