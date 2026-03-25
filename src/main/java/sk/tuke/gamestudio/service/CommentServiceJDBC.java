package sk.tuke.gamestudio.service;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class CommentServiceJDBC implements CommentService {
    private static final String URL  = "jdbc:postgresql://localhost/gamestudio";
    private static final String USER = "postgres";
    private static final String PASS = "postgres";

    private static final String ADD =
        "INSERT INTO comment (game, player, comment, commented_on)"
        + " VALUES (?, ?, ?, ?)";
    private static final String GET =
        "SELECT game, player, comment, commented_on FROM comment"
        + " WHERE game = ? ORDER BY commented_on DESC LIMIT 20";
    private static final String RESET = "DELETE FROM comment";

    private static final String COMMENTS_FILE = "comments.txt";

    @Override
    public void addComment(Comment comment) {
        try (Connection c = DriverManager.getConnection(URL, USER, PASS);
            PreparedStatement ps = c.prepareStatement(ADD)) {
            ps.setString(1, comment.getGame());
            ps.setString(2, comment.getPlayer());
            ps.setString(3, comment.getComment());
            ps.setTimestamp(4, new Timestamp(comment.getCommentedOn().getTime()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        saveToFile(comment.getGame());
    }

    private void saveToFile(String game) {
        List<Comment> all = getComments(game);

        int maxComment = 10;
        for (Comment cm : all) {
            if (cm.getComment().length() > maxComment)
                maxComment = cm.getComment().length();
        }

        String fmt  = "+----+------------------+----------------------+" + "-".repeat(maxComment + 2) + "+";
        String bottom = "+" + "-".repeat(maxComment + 47) + "+";

        try (PrintWriter pw = new PrintWriter(new FileWriter(COMMENTS_FILE, false))) {
            pw.println(fmt);
            pw.printf("| %-2s | %-16s | %-20s | %-" + maxComment + "s |%n",
                    "#", "PLAYER", "DATE", "COMMENT");
            pw.println(fmt);

            for (int i = 0; i < all.size(); i++) {
                Comment cm = all.get(i);
                String date = cm.getCommentedOn().toString().substring(0, 19);
                pw.printf("| %2d | %-16s | %-20s | %-" + maxComment + "s |%n",
                        i + 1,
                        cm.getPlayer(),
                        date,
                        cm.getComment());
            }

            pw.println(fmt);
            pw.printf("| %-" + (maxComment + 45) + "s |%n",
                    " Last updated: " + new java.util.Date().toString().substring(0, 19));
            pw.println(bottom);

        } catch (IOException e) {
            System.err.println("Warning: could not write to " + COMMENTS_FILE);
        }
    }

    @Override
    public List<Comment> getComments(String game) {
        List<Comment> list = new ArrayList<>();
        try (Connection c = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = c.prepareStatement(GET)) {
            ps.setString(1, game);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(new Comment(
                rs.getString("game"), rs.getString("player"),
                rs.getString("comment"), rs.getTimestamp("commented_on")));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    @Override
    public void reset() {
        try (Connection c = DriverManager.getConnection(URL, USER, PASS);
             Statement st = c.createStatement()) {
            st.executeUpdate(RESET);
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}