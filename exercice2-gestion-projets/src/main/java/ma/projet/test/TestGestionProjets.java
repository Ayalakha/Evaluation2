package ma.projet.test;

import static ma.projet.util.DateUtil.date;

import ma.projet.classes.Employe;
import ma.projet.classes.EmployeTache;
import ma.projet.classes.Projet;
import ma.projet.classes.Tache;
import ma.projet.service.EmployeService;
import ma.projet.service.EmployeTacheService;
import ma.projet.service.ProjetService;
import ma.projet.service.TacheService;
import ma.projet.util.HibernateUtil;

public class TestGestionProjets {

    public static void main(String[] args) {
        EmployeService employeService = new EmployeService();
        ProjetService projetService = new ProjetService();
        TacheService tacheService = new TacheService();
        EmployeTacheService employeTacheService = new EmployeTacheService();

        try {
            // ---------- Jeu de données ----------
            Employe alami = new Employe("ALAMI", "Karim", "0661000001");
            Employe safi = new Employe("SAFI", "Sara", "0661000002");
            Employe rami = new Employe("RAMI", "Omar", "0661000003");
            employeService.create(alami);
            employeService.create(safi);
            employeService.create(rami);

            Projet stock = new Projet("Gestion de stock", date("14/01/2013"), date("30/06/2013"), alami);
            Projet paie = new Projet("Gestion de paie", date("01/09/2013"), date("31/12/2013"), alami);
            Projet site = new Projet("Site e-commerce", date("15/02/2014"), date("15/07/2014"), safi);
            projetService.create(stock);
            projetService.create(paie);
            projetService.create(site);

            Tache analyse = new Tache("Analyse", date("01/02/2013"), date("15/02/2013"), 800, stock);
            Tache conception = new Tache("Conception", date("01/03/2013"), date("15/03/2013"), 1500, stock);
            Tache dev = new Tache("Développement", date("01/04/2013"), date("30/04/2013"), 4000, stock);
            Tache specs = new Tache("Spécifications", date("05/09/2013"), date("20/09/2013"), 900, paie);
            Tache maquette = new Tache("Maquettes", date("20/02/2014"), date("10/03/2014"), 1200, site);
            for (Tache t : new Tache[] { analyse, conception, dev, specs, maquette }) {
                tacheService.create(t);
            }

            employeTacheService.create(new EmployeTache(rami, analyse, date("10/02/2013"), date("20/02/2013")));
            employeTacheService.create(new EmployeTache(rami, conception, date("10/03/2013"), date("15/03/2013")));
            employeTacheService.create(new EmployeTache(safi, dev, date("10/04/2013"), date("25/04/2013")));
            employeTacheService.create(new EmployeTache(rami, dev, date("12/04/2013"), date("22/04/2013")));
            employeTacheService.create(new EmployeTache(safi, specs, date("06/09/2013"), date("18/09/2013")));
            employeTacheService.create(new EmployeTache(rami, maquette, date("21/02/2014"), date("12/03/2014")));

            // ---------- Tests CRUD ----------
            titre("CRUD");
            System.out.println("Employés : " + employeService.findAll());
            System.out.println("Projets  : " + projetService.findAll());
            System.out.println("Tâches   : " + tacheService.findAll());

            Employe temp = new Employe("TEMP", "Test", "0600000000");
            employeService.create(temp);
            temp.setTelephone("0699999999");
            employeService.update(temp);
            System.out.println("Après update : " + employeService.findById(temp.getId()));
            employeService.delete(temp);
            System.out.println("Après delete, findById(" + temp.getId() + ") = " + employeService.findById(temp.getId()));

            // ---------- EmployeService ----------
            titre("Tâches réalisées par un employé");
            employeService.afficherTachesRealisees(rami);

            titre("Projets gérés par un employé");
            employeService.afficherProjetsGeres(alami);

            // ---------- ProjetService ----------
            titre("Tâches planifiées pour un projet");
            projetService.afficherTachesPlanifiees(projetService.findById(stock.getId()));

            titre("Tâches réalisées avec dates réelles");
            projetService.afficherTachesRealisees(projetService.findById(stock.getId()));

            // ---------- TacheService ----------
            titre("Requête nommée : prix > 1000 DH");
            tacheService.afficherTachesPrixSuperieurA1000();

            titre("Tâches réalisées entre deux dates");
            tacheService.afficherTachesRealiseesEntreDates(date("01/01/2013"), date("31/12/2013"));
        } finally {
            HibernateUtil.shutdown();
        }
    }

    private static void titre(String t) {
        System.out.println();
        System.out.println("==================== " + t + " ====================");
    }
}
