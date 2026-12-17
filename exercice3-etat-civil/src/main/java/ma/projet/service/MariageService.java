package ma.projet.service;

import java.util.List;

import org.hibernate.Session;

import ma.projet.beans.Homme;
import ma.projet.beans.Mariage;
import ma.projet.dao.AbstractDao;

public class MariageService extends AbstractDao<Mariage> {

    public MariageService() {
        super(Mariage.class);
    }

    public List<Mariage> findByHomme(Homme homme) {
        try (Session s = openSession()) {
            return s.createQuery(
                    "select m from Mariage m join fetch m.femme where m.homme.id = :id order by m.dateDebut",
                    Mariage.class)
                    .setParameter("id", homme.getId())
                    .getResultList();
        }
    }
}
