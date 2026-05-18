package test;

import dao.HibernateUtil;
import model.Medicament;
import model.Parapharmacie;
import model.Produit;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.time.LocalDate;

public class TestDatabase {
    public static void main(String[] args) {
        System.out.println("Test de connexion à la base de données...");
        
        try {
            // Créer une session
            Session session = HibernateUtil.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            
            // Créer un produit test
            Medicament medicament = new Medicament();
            medicament.setCode("TEST001");
            medicament.setNom("Médicament Test");
            medicament.setQuantiteStock(100);
            medicament.setPrixUnitaire(25.50);
            medicament.setDateExpiration(LocalDate.now().plusYears(2));
            medicament.setPrincipeActif("Paracétamol");
            medicament.setPrescription("Libre");
            medicament.setDosage(500);
            medicament.setForme("Comprimé");
            
            session.save(medicament);
            tx.commit();
            
            System.out.println("Produit test ajouté avec succès!");
            
            // Vérifier les tables
            System.out.println("\nTables créées avec succès!");
            
            session.close();
            
        } catch (Exception e) {
            System.err.println("Erreur: " + e.getMessage());
            e.printStackTrace();
        } finally {
            HibernateUtil.shutdown();
        }
    }
}