package ma.projet.test;

import static ma.projet.util.DateUtil.date;

import java.util.Date;

import ma.projet.beans.Femme;
import ma.projet.beans.Homme;
import ma.projet.beans.Mariage;
import ma.projet.service.FemmeService;
import ma.projet.service.HommeService;
import ma.projet.service.MariageService;
import ma.projet.util.DateUtil;
import ma.projet.util.HibernateUtil;

public class TestEtatCivil {

    public static void main(String[] args) {
        HommeService hommeService = new HommeService();
        FemmeService femmeService = new FemmeService();
        MariageService mariageService = new MariageService();

        try {
            // ---------- 1. Créer 10 femmes et 5 hommes ----------
            Femme salima = new Femme("RAMI", "Salima", "0661100001", "Rabat", date("12/04/1968"));
            Femme amal = new Femme("ALI", "Amal", "0661100002", "Salé", date("05/07/1972"));
            Femme wafa = new Femme("ALAOUI", "Wafa", "0661100003", "Rabat", date("23/11/1978"));
            Femme karima = new Femme("ALAMI", "Karima", "0661100004", "Témara", date("30/01/1967"));
            Femme nadia = new Femme("CHAOUI", "Nadia", "0661100005", "Kénitra", date("17/03/1970"));
            Femme hind = new Femme("FASSI", "Hind", "0661100006", "Rabat", date("09/09/1975"));
            Femme leila = new Femme("BERRADA", "Leila", "0661100007", "Salé", date("02/02/1950"));
            Femme sanae = new Femme("KETTANI", "Sanae", "0661100008", "Rabat", date("14/06/1982"));
            Femme imane = new Femme("ZAHIRI", "Imane", "0661100009", "Témara", date("21/12/1985"));
            Femme houda = new Femme("OUAZZANI", "Houda", "0661100010", "Rabat", date("08/08/1980"));
            for (Femme f : new Femme[] { salima, amal, wafa, karima, nadia, hind, leila, sanae, imane, houda }) {
                femmeService.create(f);
            }

            Homme said = new Homme("SAFI", "Said", "0662200001", "Rabat", date("10/10/1960"));
            Homme youssef = new Homme("ALAMI", "Youssef", "0662200002", "Salé", date("15/05/1965"));
            Homme omar = new Homme("BENNANI", "Omar", "0662200003", "Rabat", date("01/01/1948"));
            Homme hamza = new Homme("IDRISSI", "Hamza", "0662200004", "Kénitra", date("20/03/1975"));
            Homme mehdi = new Homme("TAZI", "Mehdi", "0662200005", "Témara", date("11/11/1980"));
            for (Homme h : new Homme[] { said, youssef, omar, hamza, mehdi }) {
                hommeService.create(h);
            }

            // Mariages (dateFin = null => mariage en cours)
            mariageService.create(new Mariage(said, karima, date("03/09/1989"), date("03/09/1990"), 0));
            mariageService.create(new Mariage(said, salima, date("03/09/1990"), null, 4));
            mariageService.create(new Mariage(said, amal, date("03/09/1995"), null, 2));
            mariageService.create(new Mariage(said, wafa, date("04/11/2000"), null, 3));

            mariageService.create(new Mariage(youssef, karima, date("10/06/1992"), null, 2));
            mariageService.create(new Mariage(youssef, nadia, date("15/03/1993"), date("20/12/1998"), 1));
            mariageService.create(new Mariage(youssef, hind, date("05/05/1999"), null, 3));

            mariageService.create(new Mariage(omar, leila, date("12/07/1975"), date("01/01/1985"), 2));
            mariageService.create(new Mariage(omar, nadia, date("01/02/2001"), null, 1));

            mariageService.create(new Mariage(hamza, sanae, date("20/08/2005"), null, 2));

            mariageService.create(new Mariage(mehdi, houda, date("10/10/2008"), date("01/01/2009"), 0));
            mariageService.create(new Mariage(mehdi, imane, date("14/02/2010"), null, 1));

            // ---------- 2. Liste des femmes ----------
            titre("Liste des femmes");
            for (Femme f : femmeService.findAll()) {
                System.out.printf("%-3d%-12s%-10s née le %s%n", f.getId(), f.getNom(), f.getPrenom(),
                        DateUtil.court(f.getDateNaissance()));
            }

            // ---------- 3. Femme la plus âgée ----------
            titre("Femme la plus âgée");
            Femme agee = femmeService.findFemmeLaPlusAgee();
            System.out.println(agee.getPrenom() + " " + agee.getNom() + " née le " + DateUtil.court(agee.getDateNaissance()));

            // ---------- 4. Épouses d'un homme donné entre deux dates ----------
            titre("Épouses d'un homme entre deux dates");
            hommeService.afficherEpousesEntreDates(said, date("01/01/1989"), date("31/12/1999"));

            // ---------- 5. Nombre d'enfants d'une femme entre deux dates (requête native nommée) ----------
            titre("Nombre d'enfants d'une femme entre deux dates");
            Date d1 = date("01/01/1985");
            Date d2 = date("31/12/2000");
            System.out.println(karima.getPrenom() + " " + karima.getNom() + " : "
                    + femmeService.nbrEnfantsEntreDates(karima, d1, d2) + " enfant(s) entre le "
                    + DateUtil.court(d1) + " et le " + DateUtil.court(d2));

            // ---------- 6. Femmes mariées au moins deux fois (requête nommée) ----------
            titre("Femmes mariées deux fois ou plus");
            for (Femme f : femmeService.findFemmesMarieesAuMoinsDeuxFois()) {
                System.out.println("  - " + f.getPrenom() + " " + f.getNom());
            }

            // ---------- 7. Hommes mariés à quatre femmes entre deux dates (API Criteria) ----------
            titre("Hommes mariés à quatre femmes entre deux dates");
            Date c1 = date("01/01/1989");
            Date c2 = date("31/12/2000");
            System.out.println("Nombre d'hommes mariés à 4 femmes entre le " + DateUtil.court(c1) + " et le "
                    + DateUtil.court(c2) + " : " + hommeService.nombreHommesMariesAQuatreFemmes(c1, c2));
            for (Homme h : hommeService.findHommesMariesAQuatreFemmes(c1, c2)) {
                System.out.println("  - " + h.getNom() + " " + h.getPrenom());
            }

            // ---------- 8. Mariages d'un homme avec tous les détails ----------
            titre("Mariages d'un homme");
            hommeService.afficherMariages(said);
        } finally {
            HibernateUtil.shutdown();
        }
    }

    private static void titre(String t) {
        System.out.println();
        System.out.println("==================== " + t + " ====================");
    }
}
