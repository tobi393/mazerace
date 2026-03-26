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
        System.out.println("\n[COMMENT] Connecting to database and resetting comments...");
        service = new CommentServiceJDBC();
        service.reset();
        System.out.println("[COMMENT] Ready.");
    }

    @AfterAll
    public static void tearDown() {
        service.reset();
        System.out.println("[COMMENT] Cleaned up after all tests.");
    }

    @Test
    public void addedCommentAppearsInList() {
        System.out.println("[TEST] Adding comment and checking it appears...");
        service.addComment(new Comment("maze", "Alice", "Great game!"));
        List<Comment> comments = service.getComments("maze");
        assertFalse(comments.isEmpty());
        assertEquals("Alice", comments.get(0).getPlayer());
        assertEquals("Great game!", comments.get(0).getComment());
        System.out.println("[OK] Comment found: " + comments.get(0).getPlayer()
                + " → \"" + comments.get(0).getComment() + "\"");
    }

    @Test
    public void multipleCommentsRetrieved() {
        System.out.println("[TEST] Adding 2 comments and checking both retrieved...");
        service.reset();
        service.addComment(new Comment("maze", "A", "First"));
        service.addComment(new Comment("maze", "B", "Second"));
        int size = service.getComments("maze").size();
        assertEquals(2, size);
        System.out.println("[OK] Retrieved " + size + " comments");
    }

    @Test
    public void commentsFilteredByGame() {
        System.out.println("[TEST] Checking comments filtered by game name...");
        service.reset();
        service.addComment(new Comment("maze",  "A", "Maze comment"));
        service.addComment(new Comment("other", "B", "Other comment"));
        List<Comment> comments = service.getComments("maze");
        assertEquals(1, comments.size());
        System.out.println("[OK] Only 1 comment for 'maze', filtered out 'other'");
    }

    @Test
    public void resetClearsComments() {
        System.out.println("[TEST] Checking reset clears all comments...");
        service.addComment(new Comment("maze", "X", "delete me"));
        service.reset();
        List<Comment> comments = service.getComments("maze");
        assertTrue(comments.isEmpty());
        System.out.println("[OK] After reset: " + comments.size() + " comments");
    }
}