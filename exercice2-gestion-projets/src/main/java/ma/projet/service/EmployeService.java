package ma.projet.service;

import java.util.List;

import org.hibernate.Session;

import ma.projet.classes.Employe;
import ma.projet.classes.EmployeTache;
import ma.projet.classes.Projet;
import ma.projet.dao.AbstractDao;
import ma.projet.util.DateUtil;

public class EmployeService extends AbstractDao<Employe> {

    public EmployeService() {
        super(Employe.class);
    }

    // ---------------------------------------------------------------
    // Tâches réalisées par un employé
    // ---------------------------------------------------------------
    public List<EmployeTache> findTachesRealisees(Employe employe) {
        try (Session s = openSession()) {
            return s.createQuery(
                    "select et from EmployeTache et join fetch et.tache t "
                            + "where et.employe.id = :id order by et.dateDebutReelle",
                    EmployeTache.class)
                    .setParameter("id", employe.getId())
                    .getResultList();
        }
    }

    public void afficherTachesRealisees(Employe employe) {
        System.out.println("Employé : " + employe.getNom() + " " + employe.getPrenom());
        System.out.println("Liste des tâches réalisées :");
        System.out.printf("%-5s%-16s%-20s%-20s%s%n", "Num", "Nom", "Date Début Réelle", "Date Fin Réelle", "Projet");
        for (EmployeTache et : findTachesRealisees(employe)) {
            System.out.printf("%-5d%-16s%-20s%-20s%s%n",
                    et.getTache().getId(), et.getTache().getNom(),
                    DateUtil.court(et.getDateDebutReelle()), DateUtil.court(et.getDateFinReelle()),
                    et.getTache().getProjet() == null ? "-" : et.getTache().getProjet().getNom());
        }
    }

    // ---------------------------------------------------------------
    // Projets gérés par un employé
    // ---------------------------------------------------------------
    public List<Projet> findProjetsGeres(Employe employe) {
        try (Session s = openSession()) {
            return s.createQuery("select p from Projet p where p.chefProjet.id = :id order by p.dateDebut", Projet.class)
                    .setParameter("id", employe.getId())
                    .getResultList();
        }
    }

    public void afficherProjetsGeres(Employe employe) {
        System.out.println("Employé : " + employe.getNom() + " " + employe.getPrenom());
        System.out.println("Liste des projets gérés :");
        System.out.printf("%-5s%-22s%-14s%s%n", "Num", "Nom", "Date Début", "Date Fin");
        for (Projet p : findProjetsGeres(employe)) {
            System.out.printf("%-5d%-22s%-14s%s%n", p.getId(), p.getNom(),
                    DateUtil.court(p.getDateDebut()), DateUtil.court(p.getDateFin()));
        }
    }
}
