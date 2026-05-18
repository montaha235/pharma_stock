package app;

import dao.HibernateUtil;
import gui.MainFrame;
import utils.UIManagerConfig;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Configuration du Look and Feel moderne
        UIManagerConfig.setupModernLookAndFeel();
        
        // Démarrer l'application
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
        
        // Shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            HibernateUtil.shutdown();
            System.out.println("Application fermée proprement");
        }));
    }
}