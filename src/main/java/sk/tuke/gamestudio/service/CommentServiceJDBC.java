package sk.tuke.gamestudio.service;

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

    @Override
    public void addComment(Comment comment) {
        try (Connection c = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = c.prepareStatement(ADD)) {
            ps.setString(1, comment.getGame());
            ps.setString(2, comment.getPlayer());
            ps.setString(3, comment.getComment());
            ps.setTimestamp(4, new Timestamp(comment.getCommentedOn().getTime()));
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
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