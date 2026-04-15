package sk.tuke.gamestudio.service;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;
import java.util.List;

@Transactional
public class RatingServiceJPA implements RatingService {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void setRating(Rating rating) {
        @SuppressWarnings("unchecked")
        List<Rating> existing = entityManager
                .createQuery("SELECT r FROM Rating r WHERE r.game = :game AND r.player = :player")
                .setParameter("game",   rating.getGame())
                .setParameter("player", rating.getPlayer())
                .getResultList();

        if (existing.isEmpty()) {
            entityManager.persist(rating);
        } else {
            Rating old = existing.get(0);
            old.setRating(rating.getRating());
            old.setRatedOn(rating.getRatedOn());
            entityManager.merge(old);
        }
    }

    @Override
    public double getAverageRating(String game) {
        try {
            Double avg = (Double) entityManager
                    .createNamedQuery("Rating.getAverageRating")
                    .setParameter("game", game)
                    .getSingleResult();
            return avg != null ? avg : 0.0;
        } catch (NoResultException e) {
            return 0.0;
        }
    }

    @Override
    public void reset() {
        entityManager.createNamedQuery("Rating.reset").executeUpdate();
    }
}