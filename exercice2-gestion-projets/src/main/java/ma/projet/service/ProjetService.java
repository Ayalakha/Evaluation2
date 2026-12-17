package ma.projet.service;

import java.util.Date;
import java.util.List;

import org.hibernate.Session;

import ma.projet.classes.Projet;
import ma.projet.classes.Tache;
import ma.projet.dao.AbstractDao;
import ma.projet.util.DateUtil;

public class ProjetService extends AbstractDao<Projet> {

    public ProjetService() {
        super(Projet.class);
    }

    // ---------------------------------------------------------------
    // Tâches planifiées pour un projet
    // ---------------------------------------------------------------
    public List<Tache> findTachesPlanifiees(Projet projet) {
        try (Session s = openSession()) {
            return s.createQuery("select t from Tache t where t.projet.id = :id order by t.dateDebut", Tache.class)
                    .setParameter("id", projet.getId())
                    .getResultList();
        }
    }

    public void afficherTachesPlanifiees(Projet projet) {
        enTete(projet);
        System.out.println("Liste des tâches planifiées :");
        System.out.printf("%-5s%-16s%-20s%-20s%s%n", "Num", "Nom", "Date Début Prévue", "Date Fin Prévue", "Prix");
        for (Tache t : findTachesPlanifiees(projet)) {
            System.out.printf("%-5d%-16s%-20s%-20s%.2f DH%n", t.getId(), t.getNom(),
                    DateUtil.court(t.getDateDebut()), DateUtil.court(t.getDateFin()), t.getPrix());
        }
    }

    // ---------------------------------------------------------------
    // Tâches réalisées avec les dates réelles
    // ---------------------------------------------------------------
    /**
     * Une ligne par tâche réalisée : [id, nom, date début réelle, date fin réelle].
     * Si plusieurs employés ont travaillé sur la même tâche, on garde la première date de début
     * et la dernière date de fin.
     */
    public List<Object[]> findTachesRealisees(Projet projet) {
        try (Session s = openSession()) {
            return s.createQuery(
                    "select t.id, t.nom, min(et.dateDebutReelle), max(et.dateFinReelle) "
                            + "from EmployeTache et join et.tache t "
                            + "where t.projet.id = :id "
                            + "group by t.id, t.nom order by t.id",
                    Object[].class)
                    .setParameter("id", projet.getId())
                    .getResultList();
        }
    }

    public void afficherTachesRealisees(Projet projet) {
        enTete(projet);
        System.out.println("Liste des tâches:");
        System.out.printf("%-4s%-15s%-20s%s%n", "Num", "Nom", "Date Début Réelle", "Date Fin Réelle");
        for (Object[] r : findTachesRealisees(projet)) {
            System.out.printf("%-4s%-15s%-20s%s%n", r[0], r[1],
                    DateUtil.court((Date) r[2]), DateUtil.court((Date) r[3]));
        }
    }

    private void enTete(Projet projet) {
        System.out.println("Projet : " + projet.getId() + "      Nom : " + projet.getNom()
                + "     Date début : " + DateUtil.longue(projet.getDateDebut()));
    }
}
