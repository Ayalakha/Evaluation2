package ma.projet.service;

import java.util.Date;
import java.util.List;

import javax.persistence.TemporalType;

import org.hibernate.Session;

import ma.projet.classes.Tache;
import ma.projet.dao.AbstractDao;
import ma.projet.util.DateUtil;

public class TacheService extends AbstractDao<Tache> {

    public TacheService() {
        super(Tache.class);
    }

    // ---------------------------------------------------------------
    // Tâches dont le prix > montant (requête nommée)
    // ---------------------------------------------------------------
    public List<Tache> findByPrixSuperieur(double montant) {
        try (Session s = openSession()) {
            return s.createNamedQuery("Tache.findByPrixSuperieur", Tache.class)
                    .setParameter("prix", montant)
                    .getResultList();
        }
    }

    public void afficherTachesPrixSuperieurA1000() {
        System.out.println("Tâches dont le prix est supérieur à 1000 DH :");
        afficher(findByPrixSuperieur(1000));
    }

    // ---------------------------------------------------------------
    // Tâches réalisées entre deux dates (dates réelles)
    // ---------------------------------------------------------------
    public List<Tache> findTachesRealiseesEntreDates(Date debut, Date fin) {
        try (Session s = openSession()) {
            return s.createQuery(
                    "select distinct et.tache from EmployeTache et "
                            + "where et.dateDebutReelle >= :debut and et.dateFinReelle <= :fin",
                    Tache.class)
                    .setParameter("debut", debut, TemporalType.DATE)
                    .setParameter("fin", fin, TemporalType.DATE)
                    .getResultList();
        }
    }

    public void afficherTachesRealiseesEntreDates(Date debut, Date fin) {
        System.out.println("Tâches réalisées entre le " + DateUtil.court(debut) + " et le " + DateUtil.court(fin) + " :");
        afficher(findTachesRealiseesEntreDates(debut, fin));
    }

    private void afficher(List<Tache> taches) {
        if (taches.isEmpty()) {
            System.out.println("  (aucune tâche)");
            return;
        }
        System.out.printf("%-5s%-16s%-14s%s%n", "Num", "Nom", "Prix", "Projet");
        for (Tache t : taches) {
            System.out.printf("%-5d%-16s%-14s%s%n", t.getId(), t.getNom(), String.format("%.2f DH", t.getPrix()),
                    t.getProjet() == null ? "-" : t.getProjet().getNom());
        }
    }
}
