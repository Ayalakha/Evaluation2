package ma.projet.test;

import static ma.projet.util.DateUtil.date;

import ma.projet.classes.Categorie;
import ma.projet.classes.Commande;
import ma.projet.classes.LigneCommandeProduit;
import ma.projet.classes.Produit;
import ma.projet.service.CategorieService;
import ma.projet.service.CommandeService;
import ma.projet.service.LigneCommandeService;
import ma.projet.service.ProduitService;
import ma.projet.util.HibernateUtil;

public class TestGestionStock {

    public static void main(String[] args) {
        CategorieService categorieService = new CategorieService();
        ProduitService produitService = new ProduitService();
        CommandeService commandeService = new CommandeService();
        LigneCommandeService ligneService = new LigneCommandeService();

        try {
            // ---------- Jeu de données ----------
            Categorie accessoires = new Categorie("ACC", "Accessoires");
            Categorie ordinateurs = new Categorie("ORD", "Ordinateurs");
            Categorie imprimantes = new Categorie("IMP", "Imprimantes");
            categorieService.create(accessoires);
            categorieService.create(ordinateurs);
            categorieService.create(imprimantes);

            Produit es12 = new Produit("ES12", 120, accessoires);
            Produit zr85 = new Produit("ZR85", 100, accessoires);
            Produit ee85 = new Produit("EE85", 200, ordinateurs);
            Produit hp90 = new Produit("HP90", 1500, ordinateurs);
            Produit ab40 = new Produit("AB40", 80, imprimantes);
            for (Produit p : new Produit[] { es12, zr85, ee85, hp90, ab40 }) {
                produitService.create(p);
            }

            Commande c1 = new Commande(date("14/03/2013"));
            Commande c2 = new Commande(date("02/05/2013"));
            Commande c3 = new Commande(date("20/01/2014"));
            commandeService.create(c1);
            commandeService.create(c2);
            commandeService.create(c3);

            ligneService.create(new LigneCommandeProduit(c1, es12, 7));
            ligneService.create(new LigneCommandeProduit(c1, zr85, 14));
            ligneService.create(new LigneCommandeProduit(c1, ee85, 5));
            ligneService.create(new LigneCommandeProduit(c2, ab40, 3));
            ligneService.create(new LigneCommandeProduit(c3, hp90, 1));
            ligneService.create(new LigneCommandeProduit(c3, es12, 2));

            // ---------- Tests CRUD ----------
            titre("CRUD");
            System.out.println("Catégories : " + categorieService.findAll());
            System.out.println("Produits   : " + produitService.findAll());
            System.out.println("Commandes  : " + commandeService.findAll());

            Produit temp = new Produit("TMP01", 10, imprimantes);
            produitService.create(temp);
            temp.setPrix(15);
            produitService.update(temp);
            System.out.println("Après update : " + produitService.findById(temp.getId()));
            produitService.delete(temp);
            System.out.println("Après delete, findById(" + temp.getId() + ") = " + produitService.findById(temp.getId()));

            // ---------- Produits par catégorie ----------
            titre("Produits par catégorie");
            for (Categorie c : categorieService.findAll()) {
                produitService.afficherProduitsParCategorie(c);
                System.out.println();
            }

            // ---------- Produits commandés entre deux dates ----------
            titre("Produits commandés entre deux dates");
            produitService.afficherProduitsCommandesEntreDates(date("01/01/2013"), date("31/12/2013"));

            // ---------- Produits d'une commande ----------
            titre("Produits d'une commande donnée");
            produitService.afficherProduitsCommande(commandeService.findById(c1.getId()));

            // ---------- Requête nommée : prix > 100 ----------
            titre("Requête nommée : prix > 100 DH");
            produitService.afficherProduitsPrixSuperieurA100();
        } finally {
            HibernateUtil.shutdown();
        }
    }

    private static void titre(String t) {
        System.out.println();
        System.out.println("==================== " + t + " ====================");
    }
}
