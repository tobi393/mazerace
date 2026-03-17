package sk.tuke.gamestudio.game;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import sk.tuke.gamestudio.service.Comment;
import sk.tuke.gamestudio.service.CommentService;
import sk.tuke.gamestudio.service.CommentServiceJDBC;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CommentServiceTest {

    private static CommentService service;

    @BeforeAll
    public static void setUp() {
        service = new CommentServiceJDBC();
        service.reset();
    }

    @AfterAll
    public static void tearDown() {
        service.reset();
    }

    @Test
    public void addedCommentAppearsInList() {
        service.addComment(new Comment("maze", "Alice", "Great game!"));
        List<Comment> comments = service.getComments("maze");
        assertFalse(comments.isEmpty());
        assertEquals("Alice", comments.get(0).getPlayer());
        assertEquals("Great game!", comments.get(0).getComment());
    }

    @Test
    public void multipleCommentsRetrieved() {
        service.reset();
        service.addComment(new Comment("maze", "A", "First"));
        service.addComment(new Comment("maze", "B", "Second"));
        assertEquals(2, service.getComments("maze").size());
    }

    @Test
    public void commentsFilteredByGame() {
        service.reset();
        service.addComment(new Comment("maze", "A", "Maze comment"));
        service.addComment(new Comment("other", "B", "Other comment"));
        assertEquals(1, service.getComments("maze").size());
    }

    @Test
    public void resetClearsComments() {
        service.addComment(new Comment("maze", "X", "delete me"));
        service.reset();
        assertTrue(service.getComments("maze").isEmpty());
    }
}