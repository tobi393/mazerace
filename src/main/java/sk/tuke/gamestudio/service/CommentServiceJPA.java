package sk.tuke.gamestudio.service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;
import java.util.List;

@Transactional
public class CommentServiceJPA implements CommentService {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void addComment(Comment comment) {
        entityManager.persist(comment);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Comment> getComments(String game) {
        return entityManager
                .createNamedQuery("Comment.getComments")
                .setParameter("game", game)
                .setMaxResults(20)
                .getResultList();
    }

    @Override
    public void reset() {
        entityManager.createNamedQuery("Comment.reset").executeUpdate();
    }
}