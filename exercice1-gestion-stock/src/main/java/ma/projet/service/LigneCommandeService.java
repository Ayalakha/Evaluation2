package ma.projet.service;

import java.util.List;

import org.hibernate.Session;

import ma.projet.classes.Commande;
import ma.projet.classes.LigneCommandeProduit;
import ma.projet.dao.AbstractDao;

public class LigneCommandeService extends AbstractDao<LigneCommandeProduit> {

    public LigneCommandeService() {
        super(LigneCommandeProduit.class);
    }

    /** Lignes (produit + quantité) d'une commande donnée. */
    public List<LigneCommandeProduit> findByCommande(Commande commande) {
        try (Session s = openSession()) {
            return s.createQuery(
                    "select l from LigneCommandeProduit l join fetch l.produit "
                            + "where l.commande.id = :id order by l.id",
                    LigneCommandeProduit.class)
                    .setParameter("id", commande.getId())
                    .getResultList();
        }
    }
}
