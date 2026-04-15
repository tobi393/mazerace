package sk.tuke.gamestudio.service;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"game", "player"}))
@NamedQuery(
    name  = "Rating.getAverageRating",
    query = "SELECT AVG(r.rating) FROM Rating r WHERE r.game = :game"
)
@NamedQuery(
    name  = "Rating.reset",
    query = "DELETE FROM Rating"
)
public class Rating implements Serializable {

    @Id
    @GeneratedValue
    private int ident;

    private String game;
    private String player;
    private int    rating;
    private Date   ratedOn;

    public Rating() {}

    public Rating(String game, String player, int rating) {
        if (rating < 1 || rating > 5)
            throw new IllegalArgumentException("Rating must be 1-5");
        this.game    = game;
        this.player  = player;
        this.rating  = rating;
        this.ratedOn = new Date();
    }

    public Rating(String game, String player, int rating, Date ratedOn) {
        this(game, player, rating);
        this.ratedOn = ratedOn;
    }

    public int    getIdent()   { return ident; }
    public void   setIdent(int ident)     { this.ident   = ident; }
    public String getGame()    { return game; }
    public String getPlayer()  { return player; }
    public int    getRating()  { return rating; }
    public void   setRating(int rating)   { this.rating  = rating; }
    public Date   getRatedOn() { return ratedOn; }
    public void   setRatedOn(Date ratedOn){ this.ratedOn = ratedOn; }

    @Override
    public String toString() {
        return "Rating{game='" + game + "', player='" + player
                + "', rating=" + rating + ", ratedOn=" + ratedOn + '}';
    }
}