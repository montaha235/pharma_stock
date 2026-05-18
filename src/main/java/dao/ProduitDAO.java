// dao/ProduitDAO.java
package dao;

import model.Produit;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import java.time.LocalDate;
import java.util.List;

public class ProduitDAO {
    
    // Create
    @SuppressWarnings("deprecation")
	public void save(Produit produit) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.saveOrUpdate(produit);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }
    
    // Read
    public Produit findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Produit.class, id);
        }
    }
    
    public Produit findByCode(String code) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Produit> query = session.createQuery(
                "FROM Produit WHERE code = :code", Produit.class);
            query.setParameter("code", code);
            return query.uniqueResult();
        }
    }
    
    public List<Produit> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Produit", Produit.class).list();
        }
    }
    
    // Update
    public void update(Produit produit) {
        save(produit); // saveOrUpdate gère les deux
    }
    
    // Delete
    public void delete(Produit produit) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.delete(produit);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }
    
    // Requête avec index sur date_expiration pour performance
    public List<Produit> findProduitsBientotPerimes(int jours) {
        LocalDate seuil = LocalDate.now().plusDays(jours);
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // L'index sur date_expiration optimise cette requête
            Query<Produit> query = session.createQuery(
                "FROM Produit p WHERE p.dateExpiration <= :seuil AND p.dateExpiration >= :now " +
                "ORDER BY p.dateExpiration", Produit.class);
            query.setParameter("seuil", seuil);
            query.setParameter("now", LocalDate.now());
            return query.list();
        }
    }
    
    public List<Produit> findProduitsEnAlerte() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Produit> query = session.createQuery(
                "FROM Produit p WHERE p.quantiteStock <= p.seuilAlerte", Produit.class);
            return query.list();
        }
    }
}