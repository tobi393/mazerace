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
        service = new ScoreServiceJDBC();
        service.reset();
    }

    @AfterAll
    public static void tearDown() {
        service.reset();
    }

    @Test
    public void addedScoreAppearsInTopScores() {
        service.addScore(new Score("maze", "TestPlayer", 500));
        List<Score> scores = service.getTopScores("maze");
        assertFalse(scores.isEmpty());
        assertEquals("TestPlayer", scores.get(0).getPlayer());
        assertEquals(500, scores.get(0).getScore());
    }

    @Test
    public void topScoresAreSortedDescending() {
        service.reset();
        service.addScore(new Score("maze", "Alice", 100));
        service.addScore(new Score("maze", "Bob", 900));
        service.addScore(new Score("maze", "Carol", 500));
        List<Score> scores = service.getTopScores("maze");
        assertEquals(3, scores.size());
        assertTrue(scores.get(0).getScore() >= scores.get(1).getScore());
        assertTrue(scores.get(1).getScore() >= scores.get(2).getScore());
    }

    @Test
    public void topScoresLimitedToTen() {
        service.reset();
        for (int i = 0; i < 15; i++) {
            service.addScore(new Score("maze", "Player" + i, i * 10));
        }
        assertTrue(service.getTopScores("maze").size() <= 10);
    }

    @Test
    public void resetClearsAllScores() {
        service.addScore(new Score("maze", "X", 999));
        service.reset();
        assertTrue(service.getTopScores("maze").isEmpty());
    }
}