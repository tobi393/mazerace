package sk.tuke.gamestudio.service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

public class RatingServiceJDBC implements RatingService {
    private static final String URL  = "jdbc:postgresql://localhost/gamestudio";
    private static final String USER = "postgres";
    private static final String PASS = "postgres";

    private static final String SET =
        "INSERT INTO rating (game, player, rating, rated_on) VALUES (?,?,?,?)"
        + " ON CONFLICT (game, player)"
        + " DO UPDATE SET rating = EXCLUDED.rating, rated_on = EXCLUDED.rated_on";
    private static final String GET_AVG =
        "SELECT AVG(rating) FROM rating WHERE game = ?";
    private static final String RESET = "DELETE FROM rating";

    @Override
    public void setRating(Rating rating) {
        try (Connection c = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = c.prepareStatement(SET)) {
            ps.setString(1, rating.getGame());
            ps.setString(2, rating.getPlayer());
            ps.setInt(3, rating.getRating());
            ps.setTimestamp(4, new Timestamp(rating.getRatedOn().getTime()));
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public double getAverageRating(String game) {
        try (Connection c = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = c.prepareStatement(GET_AVG)) {
            ps.setString(1, game);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getDouble(1) : 0.0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public void reset() {
        try (Connection c = DriverManager.getConnection(URL, USER, PASS);
             Statement st = c.createStatement()) {
            st.executeUpdate(RESET);
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}