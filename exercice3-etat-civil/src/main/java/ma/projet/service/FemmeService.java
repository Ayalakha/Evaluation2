package ma.projet.service;

import java.util.Date;
import java.util.List;

import javax.persistence.TemporalType;

import org.hibernate.Session;

import ma.projet.beans.Femme;
import ma.projet.dao.AbstractDao;

public class FemmeService extends AbstractDao<Femme> {

    public FemmeService() {
        super(Femme.class);
    }

    /** Requête native nommée : nombre d'enfants d'une femme (mariages commencés entre debut et fin). */
    public int nbrEnfantsEntreDates(Femme femme, Date debut, Date fin) {
        try (Session s = openSession()) {
            Number n = (Number) s.getNamedNativeQuery("Femme.nbrEnfantsEntreDates")
                    .setParameter("femmeId", femme.getId())
                    .setParameter("debut", debut, TemporalType.DATE)
                    .setParameter("fin", fin, TemporalType.DATE)
                    .getSingleResult();
            return n == null ? 0 : n.intValue();
        }
    }

    /** Requête nommée : femmes mariées au moins deux fois. */
    public List<Femme> findFemmesMarieesAuMoinsDeuxFois() {
        try (Session s = openSession()) {
            return s.createNamedQuery("Femme.marieesAuMoinsDeuxFois", Femme.class).getResultList();
        }
    }

    /** Femme ayant la date de naissance la plus ancienne. */
    public Femme findFemmeLaPlusAgee() {
        try (Session s = openSession()) {
            return s.createQuery("select f from Femme f order by f.dateNaissance asc", Femme.class)
                    .setMaxResults(1)
                    .uniqueResult();
        }
    }
}
