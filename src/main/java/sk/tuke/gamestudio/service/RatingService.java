package sk.tuke.gamestudio.service;

public interface RatingService {
    void setRating(Rating rating);
    double getAverageRating(String game);
    void reset();
}