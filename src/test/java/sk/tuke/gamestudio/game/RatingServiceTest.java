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
        service = new RatingServiceJDBC();
        service.reset();
    }

    @AfterAll
    public static void tearDown() {
        service.reset();
    }

    @Test
    public void averageRatingOfNoRatingsIsZero() {
        service.reset();
        assertEquals(0.0, service.getAverageRating("maze"), 0.001);
    }

    @Test
    public void singleRatingReturnsCorrectAverage() {
        service.reset();
        service.setRating(new Rating("maze", "Alice", 4));
        assertEquals(4.0, service.getAverageRating("maze"), 0.001);
    }

    @Test
    public void averageRatingCalculatedCorrectly() {
        service.reset();
        service.setRating(new Rating("maze", "Alice", 4));
        service.setRating(new Rating("maze", "Bob", 2));
        assertEquals(3.0, service.getAverageRating("maze"), 0.001);
    }

    @Test
    public void playerCanUpdateTheirRating() {
        service.reset();
        service.setRating(new Rating("maze", "Alice", 2));
        service.setRating(new Rating("maze", "Alice", 5));
        assertEquals(5.0, service.getAverageRating("maze"), 0.001);
    }

    @Test
    public void invalidRatingThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Rating("maze", "X", 0));
        assertThrows(IllegalArgumentException.class,
                () -> new Rating("maze", "X", 6));
    }

    @Test
    public void resetClearsRatings() {
        service.setRating(new Rating("maze", "Z", 5));
        service.reset();
        assertEquals(0.0, service.getAverageRating("maze"), 0.001);
    }
}