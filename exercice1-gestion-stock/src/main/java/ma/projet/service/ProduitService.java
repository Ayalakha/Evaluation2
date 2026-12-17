package ma.projet.service;

import java.util.Date;
import java.util.List;

import javax.persistence.TemporalType;

import org.hibernate.Session;

import ma.projet.classes.Categorie;
import ma.projet.classes.Commande;
import ma.projet.classes.LigneCommandeProduit;
import ma.projet.classes.Produit;
import ma.projet.dao.AbstractDao;
import ma.projet.util.DateUtil;

public class ProduitService extends AbstractDao<Produit> {

    private final LigneCommandeService ligneCommandeService = new LigneCommandeService();

    public ProduitService() {
        super(Produit.class);
    }

    // ---------------------------------------------------------------
    // 1. Produits par catégorie
    // ---------------------------------------------------------------
    public List<Produit> findByCategorie(Categorie categorie) {
        try (Session s = openSession()) {
            return s.createQuery(
                    "select p from Produit p where p.categorie.id = :id order by p.reference", Produit.class)
                    .setParameter("id", categorie.getId())
                    .getResultList();
        }
    }

    public void afficherProduitsParCategorie(Categorie categorie) {
        System.out.println("Catégorie : " + categorie.getCode() + " - " + categorie.getLibelle());
        afficherTableProduits(findByCategorie(categorie));
    }

    // ---------------------------------------------------------------
    // 2. Produits commandés entre deux dates
    // ---------------------------------------------------------------
    public List<Produit> findProduitsCommandesEntreDates(Date debut, Date fin) {
        try (Session s = openSession()) {
            return s.createQuery(
                    "select distinct l.produit from LigneCommandeProduit l "
                            + "where l.commande.date between :debut and :fin",
                    Produit.class)
                    .setParameter("debut", debut, TemporalType.DATE)
                    .setParameter("fin", fin, TemporalType.DATE)
                    .getResultList();
        }
    }

    public void afficherProduitsCommandesEntreDates(Date debut, Date fin) {
        System.out.println("Produits commandés entre le " + DateUtil.court(debut) + " et le " + DateUtil.court(fin) + " :");
        afficherTableProduits(findProduitsCommandesEntreDates(debut, fin));
    }

    // ---------------------------------------------------------------
    // 3. Produits d'une commande donnée
    // ---------------------------------------------------------------
    public void afficherProduitsCommande(Commande commande) {
        List<LigneCommandeProduit> lignes = ligneCommandeService.findByCommande(commande);
        System.out.println("Commande : " + commande.getId() + "     Date : " + DateUtil.longue(commande.getDate()));
        System.out.println("Liste des produits :");
        System.out.printf("%-12s%-8s%s%n", "Référence", "Prix", "Quantité");
        for (LigneCommandeProduit l : lignes) {
            System.out.printf("%-12s%-8s%d%n",
                    l.getProduit().getReference(), prix(l.getProduit().getPrix()), l.getQuantite());
        }
    }

    // ---------------------------------------------------------------
    // 4. Produits dont le prix > montant (requête nommée)
    // ---------------------------------------------------------------
    public List<Produit> findByPrixSuperieur(double montant) {
        try (Session s = openSession()) {
            return s.createNamedQuery("Produit.findByPrixSuperieur", Produit.class)
                    .setParameter("prix", montant)
                    .getResultList();
        }
    }

    public void afficherProduitsPrixSuperieurA100() {
        System.out.println("Produits dont le prix est supérieur à 100 DH :");
        afficherTableProduits(findByPrixSuperieur(100));
    }

    // ---------------------------------------------------------------
    // Utilitaires d'affichage
    // ---------------------------------------------------------------
    private void afficherTableProduits(List<Produit> produits) {
        if (produits.isEmpty()) {
            System.out.println("  (aucun produit)");
            return;
        }
        System.out.printf("%-12s%-10s%s%n", "Référence", "Prix", "Catégorie");
        for (Produit p : produits) {
            System.out.printf("%-12s%-10s%s%n", p.getReference(), prix(p.getPrix()),
                    p.getCategorie() == null ? "-" : p.getCategorie().getLibelle());
        }
    }

    /** 120.0 -> "120 DH", 99.5 -> "99,50 DH" */
    private static String prix(double prix) {
        return (prix == Math.rint(prix) ? String.valueOf((long) prix) : String.format("%.2f", prix)) + " DH";
    }
}
