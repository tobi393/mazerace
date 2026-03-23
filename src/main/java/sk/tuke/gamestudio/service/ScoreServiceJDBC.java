package sk.tuke.gamestudio.service;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.util.*;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class ScoreServiceJDBC implements ScoreService {
    private static final String URL  = "jdbc:postgresql://localhost/gamestudio";
    private static final String USER = "postgres";
    private static final String PASS = "postgres";
    private static final String LOG_FILE = "scores.txt";

    private static final String ADD =
            "INSERT INTO score (game, player, score, played_on) VALUES (?, ?, ?, ?)";
    private static final String GET_TOP =
            "SELECT game, player, score, played_on FROM score" +
            " WHERE game = ? ORDER BY score DESC LIMIT 10";
    private static final String RESET = "DELETE FROM score";


    @Override
    public void addScore(Score score) {
        // Сохранить в БД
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

        // Сохранить в TXT
        saveToFile(score);
    }

        private void saveToFile(Score newScore) {
        List<Score> all = getTopScores(newScore.getGame());

        try (PrintWriter pw = new PrintWriter(new FileWriter(LOG_FILE, false))) {
            String line      = "+----+------------------+--------+----------------------+";
            String lineBottom = "+" + "-".repeat(55) + "+";

            pw.println(line);
            pw.printf("| %-2s | %-16s | %-6s | %-20s |%n", "#", "PLAYER", "SCORE", "DATE");
            pw.println(line);

            for (int i = 0; i < all.size(); i++) {
                Score s = all.get(i);
                String medal = i == 0 ? " 🥇" : i == 1 ? " 🥈" : i == 2 ? " 🥉" : "   ";
                pw.printf("| %2d | %-16s | %6d | %-20s |%n",
                        i + 1,
                        s.getPlayer() + medal,
                        s.getScore(),
                        s.getPlayedOn().toString().substring(0, 19));
            }

            pw.println(line);
            pw.printf("| %-53s |%n",
                    " Last updated: " + new java.util.Date().toString().substring(0, 19));
            pw.println(lineBottom);

        } catch (IOException e) {
            System.err.println("Warning: could not write to " + LOG_FILE);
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
                    rs.getInt("score"), rs.getTimestamp("played_on")));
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