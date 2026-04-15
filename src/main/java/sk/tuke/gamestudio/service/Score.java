package sk.tuke.gamestudio.service;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@NamedQuery(
    name  = "Score.getTopScores",
    query = "SELECT s FROM Score s WHERE s.game = :game ORDER BY s.score DESC"
)
@NamedQuery(
    name  = "Score.reset",
    query = "DELETE FROM Score"
)
public class Score implements Serializable {

    @Id
    @GeneratedValue
    private int ident;

    private String game;
    private String player;
    private int score;
    private Date playedOn;

    public Score() {}

    public Score(String game, String player, int score) {
        this.game     = game;
        this.player   = player;
        this.score    = score;
        this.playedOn = new Date();
    }

    public Score(String game, String player, int score, Date playedOn) {
        this.game     = game;
        this.player   = player;
        this.score    = score;
        this.playedOn = playedOn;
    }

    public int    getIdent()    { return ident; }
    public void   setIdent(int ident) { this.ident = ident; }
    public String getGame()     { return game; }
    public String getPlayer()   { return player; }
    public int    getScore()    { return score; }
    public Date   getPlayedOn() { return playedOn; }

    @Override
    public String toString() {
        return "Score{game='" + game + "', player='" + player
                + "', score=" + score + ", playedOn=" + playedOn + '}';
    }
}