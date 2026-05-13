package sk.tuke.gamestudio.service;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Transactional
public class UserServiceJPA implements UserService {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void register(String username, String password) throws UserServiceException {
        if (username == null || username.trim().isEmpty())
            throw new UserServiceException("Username cannot be empty.");
        if (password == null || password.length() < 4)
            throw new UserServiceException("Password must be at least 4 characters.");

        // Check if username already exists
        try {
            entityManager.createNamedQuery("User.findByUsername")
                    .setParameter("username", username.trim())
                    .getSingleResult();
            throw new UserServiceException("Username '" + username + "' is already taken.");
        } catch (NoResultException e) {
            // Good — username is free
        }

        GameUser user = new GameUser(username.trim(), hash(password));
        entityManager.persist(user);
    }

    @Override
    public GameUser login(String username, String password) throws UserServiceException {
        if (username == null || password == null)
            throw new UserServiceException("Username and password are required.");
        try {
            GameUser user = (GameUser) entityManager
                    .createNamedQuery("User.findByUsername")
                    .setParameter("username", username.trim())
                    .getSingleResult();
            if (!user.getPasswordHash().equals(hash(password)))
                throw new UserServiceException("Incorrect password.");
            return user;
        } catch (NoResultException e) {
            throw new UserServiceException("User '" + username + "' not found.");
        }
    }

    private String hash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}