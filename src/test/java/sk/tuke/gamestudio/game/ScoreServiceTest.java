package sk.tuke.gamestudio.game;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import sk.tuke.gamestudio.service.Score;
import sk.tuke.gamestudio.service.ScoreService;
import sk.tuke.gamestudio.service.ScoreServiceJDBC;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ScoreServiceTest {
    private static ScoreService service;

    @BeforeAll
    public static void setUp() {
        System.out.println("\n[SCORE] Connecting to database and resetting scores...");
        service = new ScoreServiceJDBC();
        service.reset();
        System.out.println("[SCORE] Ready.");
    }

    @AfterAll
    public static void tearDown() {
        service.reset();
        System.out.println("[SCORE] Cleaned up after all tests.");
    }

    @Test
    public void addedScoreAppearsInTopScores() {
        System.out.println("[TEST] Adding score and checking it appears...");
        service.addScore(new Score("maze", "TestPlayer", 500));
        List<Score> scores = service.getTopScores("maze");
        assertFalse(scores.isEmpty());
        assertEquals("TestPlayer", scores.get(0).getPlayer());
        assertEquals(500, scores.get(0).getScore());
        System.out.println("[OK] Score found: " + scores.get(0).getPlayer()
                + " → " + scores.get(0).getScore() + " pts");
    }

    @Test
    public void topScoresAreSortedDescending() {
        System.out.println("[TEST] Checking scores are sorted descending...");
        service.reset();
        service.addScore(new Score("maze", "Alice", 100));
        service.addScore(new Score("maze", "Bob", 900));
        service.addScore(new Score("maze", "Carol", 500));
        List<Score> scores = service.getTopScores("maze");
        assertEquals(3, scores.size());
        assertTrue(scores.get(0).getScore() >= scores.get(1).getScore());
        assertTrue(scores.get(1).getScore() >= scores.get(2).getScore());
        System.out.println("[OK] Order: "
                + scores.get(0).getPlayer() + "(" + scores.get(0).getScore() + ") > "
                + scores.get(1).getPlayer() + "(" + scores.get(1).getScore() + ") > "
                + scores.get(2).getPlayer() + "(" + scores.get(2).getScore() + ")");
    }

    @Test
    public void topScoresLimitedToTen() {
        System.out.println("[TEST] Checking top scores limited to 10 (adding 15)...");
        service.reset();
        for (int i = 0; i < 15; i++)
            service.addScore(new Score("maze", "Player" + i, i * 10));
        int size = service.getTopScores("maze").size();
        assertTrue(size <= 10);
        System.out.println("[OK] Returned " + size + " scores (max 10)");
    }

    @Test
    public void resetClearsAllScores() {
        System.out.println("[TEST] Checking reset clears all scores...");
        service.addScore(new Score("maze", "X", 999));
        service.reset();
        List<Score> scores = service.getTopScores("maze");
        assertTrue(scores.isEmpty());
        System.out.println("[OK] After reset: " + scores.size() + " scores");
    }
}