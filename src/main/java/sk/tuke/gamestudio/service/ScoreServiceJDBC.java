package sk.tuke.gamestudio.service;
import java.sql.*;
import java.util.*;

public class ScoreServiceJDBC implements ScoreService {
    private static final String URL  = "jdbc:postgresql://localhost/gamestudio";
    private static final String USER = "postgres";
    private static final String PASS = "postgres";

    private static final String ADD =
        "INSERT INTO score (game, player, score, played_on)"
        + " VALUES (?, ?, ?, ?)";
    private static final String GET_TOP =
        "SELECT game, player, score, played_on FROM score"
        + " WHERE game = ? ORDER BY score DESC LIMIT 10";
    private static final String RESET = "DELETE FROM score";

    @Override
    public void addScore(Score score) {
        try (Connection c = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = c.prepareStatement(ADD)) {
            ps.setString(1, score.getGame());
            ps.setString(2, score.getPlayer());
            ps.setInt(3, score.getScore());
            ps.setTimestamp(4, new Timestamp(score.getPlayedOn().getTime()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error saving score", e);
        }
    }

    @Override
    public List<Score> getTopScores(String game) {
        List<Score> list = new ArrayList<>();
        try (Connection c = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = c.prepareStatement(GET_TOP)) {
            ps.setString(1, game);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(new Score(
                rs.getString("game"), rs.getString("player"),
                rs.getInt("score"),   rs.getTimestamp("played_on")));
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching scores", e);
        }
        return list;
    }

    @Override
    public void reset() {
        try (Connection c = DriverManager.getConnection(URL, USER, PASS);
             Statement st = c.createStatement()) {
            st.executeUpdate(RESET);
        } catch (SQLException e) {
            throw new RuntimeException("Error resetting scores", e);
        }
    }
}