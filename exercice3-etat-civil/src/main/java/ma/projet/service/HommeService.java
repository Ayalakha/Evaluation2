package ma.projet.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.TemporalType;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.persistence.criteria.Subquery;

import org.hibernate.Session;

import ma.projet.beans.Femme;
import ma.projet.beans.Homme;
import ma.projet.beans.Mariage;
import ma.projet.dao.AbstractDao;
import ma.projet.util.DateUtil;

public class HommeService extends AbstractDao<Homme> {

    private final MariageService mariageService = new MariageService();

    public HommeService() {
        super(Homme.class);
    }

    // ---------------------------------------------------------------
    // Épouses d'un homme entre deux dates (date de début du mariage)
    // ---------------------------------------------------------------
    public List<Femme> findEpousesEntreDates(Homme homme, Date debut, Date fin) {
        try (Session s = openSession()) {
            return s.createQuery(
                    "select distinct m.femme from Mariage m "
                            + "where m.homme.id = :id and m.dateDebut between :debut and :fin",
                    Femme.class)
                    .setParameter("id", homme.getId())
                    .setParameter("debut", debut, TemporalType.DATE)
                    .setParameter("fin", fin, TemporalType.DATE)
                    .getResultList();
        }
    }

    public void afficherEpousesEntreDates(Homme homme, Date debut, Date fin) {
        System.out.println("Épouses de " + nomComplet(homme) + " entre le " + DateUtil.court(debut)
                + " et le " + DateUtil.court(fin) + " :");
        List<Femme> epouses = findEpousesEntreDates(homme, debut, fin);
        if (epouses.isEmpty()) {
            System.out.println("  (aucune)");
        }
        for (Femme f : epouses) {
            System.out.println("  - " + (f.getPrenom() + " " + f.getNom()).toUpperCase()
                    + "  (née le " + DateUtil.court(f.getDateNaissance()) + ")");
        }
    }

    // ---------------------------------------------------------------
    // API Criteria : hommes mariés à quatre femmes entre deux dates
    // ---------------------------------------------------------------
    /** Hommes ayant épousé exactement 4 femmes différentes avec un mariage commencé entre debut et fin. */
    private Predicate marieAQuatreFemmes(CriteriaBuilder cb, CriteriaQuery<?> cq, Root<Homme> h, Date debut, Date fin) {
        Subquery<Long> sq = cq.subquery(Long.class);
        Root<Mariage> m = sq.from(Mariage.class);
        sq.select(cb.countDistinct(m.get("femme")))
          .where(cb.equal(m.get("homme"), h),
                 cb.between(m.<Date>get("dateDebut"), debut, fin));
        return cb.equal(sq, 4L);
    }

    public long nombreHommesMariesAQuatreFemmes(Date debut, Date fin) {
        try (Session s = openSession()) {
            CriteriaBuilder cb = s.getCriteriaBuilder();
            CriteriaQuery<Long> cq = cb.createQuery(Long.class);
            Root<Homme> h = cq.from(Homme.class);
            cq.select(cb.count(h)).where(marieAQuatreFemmes(cb, cq, h, debut, fin));
            return s.createQuery(cq).getSingleResult();
        }
    }

    public List<Homme> findHommesMariesAQuatreFemmes(Date debut, Date fin) {
        try (Session s = openSession()) {
            CriteriaBuilder cb = s.getCriteriaBuilder();
            CriteriaQuery<Homme> cq = cb.createQuery(Homme.class);
            Root<Homme> h = cq.from(Homme.class);
            cq.select(h).where(marieAQuatreFemmes(cb, cq, h, debut, fin));
            return s.createQuery(cq).getResultList();
        }
    }

    // ---------------------------------------------------------------
    // Mariages d'un homme avec tous les détails
    // ---------------------------------------------------------------
    public void afficherMariages(Homme homme) {
        List<Mariage> enCours = new ArrayList<>();
        List<Mariage> echoues = new ArrayList<>();
        for (Mariage m : mariageService.findByHomme(homme)) {
            (m.isEnCours() ? enCours : echoues).add(m);
        }

        System.out.println("Nom : " + nomComplet(homme));
        System.out.println("Mariages En Cours :");
        int i = 1;
        for (Mariage m : enCours) {
            System.out.printf("%d. Femme : %-14sDate Début : %-14sNbr Enfants : %d%n",
                    i++, nomFemme(m.getFemme()), DateUtil.court(m.getDateDebut()), m.getNbrEnfant());
        }
        System.out.println();
        System.out.println("Mariages échoués :");
        i = 1;
        for (Mariage m : echoues) {
            System.out.printf("%d. Femme : %-14sDate Début : %-14s%n", i++, nomFemme(m.getFemme()), DateUtil.court(m.getDateDebut()));
            System.out.printf("Date Fin : %-14sNbr Enfants : %d%n", DateUtil.court(m.getDateFin()), m.getNbrEnfant());
        }
    }

    private static String nomComplet(Homme h) {
        return (h.getNom() + " " + h.getPrenom()).toUpperCase();
    }

    private static String nomFemme(Femme f) {
        return (f.getPrenom() + " " + f.getNom()).toUpperCase();
    }
}
