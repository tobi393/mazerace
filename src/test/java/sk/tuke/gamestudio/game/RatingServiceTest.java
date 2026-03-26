package sk.tuke.gamestudio.game;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import sk.tuke.gamestudio.service.Rating;
import sk.tuke.gamestudio.service.RatingService;
import sk.tuke.gamestudio.service.RatingServiceJDBC;

import static org.junit.jupiter.api.Assertions.*;

public class RatingServiceTest {
    private static RatingService service;

    @BeforeAll
    public static void setUp() {
        System.out.println("\n[RATING] Connecting to database and resetting ratings...");
        service = new RatingServiceJDBC();
        service.reset();
        System.out.println("[RATING] Ready.");
    }

    @AfterAll
    public static void tearDown() {
        service.reset();
        System.out.println("[RATING] Cleaned up after all tests.");
    }

    @Test
    public void averageRatingOfNoRatingsIsZero() {
        System.out.println("[TEST] Checking average with no ratings is 0...");
        service.reset();
        double avg = service.getAverageRating("maze");
        assertEquals(0.0, avg, 0.001);
        System.out.println("[OK] Average with no ratings: " + avg);
    }

    @Test
    public void singleRatingReturnsCorrectAverage() {
        System.out.println("[TEST] Checking single rating average...");
        service.reset();
        service.setRating(new Rating("maze", "Alice", 4));
        double avg = service.getAverageRating("maze");
        assertEquals(4.0, avg, 0.001);
        System.out.println("[OK] Single rating 4 → average: " + avg);
    }

    @Test
    public void averageRatingCalculatedCorrectly() {
        System.out.println("[TEST] Checking average of ratings 4 and 2 = 3.0...");
        service.reset();
        service.setRating(new Rating("maze", "Alice", 4));
        service.setRating(new Rating("maze", "Bob", 2));
        double avg = service.getAverageRating("maze");
        assertEquals(3.0, avg, 0.001);
        System.out.println("[OK] (4+2)/2 = " + avg);
    }

    @Test
    public void playerCanUpdateTheirRating() {
        System.out.println("[TEST] Checking player can update their rating...");
        service.reset();
        service.setRating(new Rating("maze", "Alice", 2));
        service.setRating(new Rating("maze", "Alice", 5));
        double avg = service.getAverageRating("maze");
        assertEquals(5.0, avg, 0.001);
        System.out.println("[OK] Alice updated 2→5, average: " + avg);
    }

    @Test
    public void invalidRatingThrowsException() {
        System.out.println("[TEST] Checking invalid ratings (0 and 6) throw exception...");
        assertThrows(IllegalArgumentException.class, () -> new Rating("maze", "X", 0));
        assertThrows(IllegalArgumentException.class, () -> new Rating("maze", "X", 6));
        System.out.println("[OK] Rating 0 and 6 correctly throw IllegalArgumentException");
    }

    @Test
    public void resetClearsRatings() {
        System.out.println("[TEST] Checking reset clears all ratings...");
        service.setRating(new Rating("maze", "Z", 5));
        service.reset();
        double avg = service.getAverageRating("maze");
        assertEquals(0.0, avg, 0.001);
        System.out.println("[OK] After reset average: " + avg);
    }
}