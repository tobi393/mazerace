package sk.tuke.gamestudio.service;

import java.util.Date;

public class Rating {
    private String game, player;
    private int rating;
    private Date ratedOn;

    public Rating(String game, String player, int rating) {
        if (rating < 1 || rating > 5)
            throw new IllegalArgumentException("Rating must be 1-5");
        this.game = game; this.player = player;
        this.rating = rating; this.ratedOn = new Date();
    }
    public Rating(String game, String player, int rating, Date ratedOn) {
        this(game, player, rating); this.ratedOn = ratedOn;
    }
    public String getGame()   { return game; }
    public String getPlayer() { return player; }
    public int getRating()    { return rating; }
    public Date getRatedOn()  { return ratedOn; }
}