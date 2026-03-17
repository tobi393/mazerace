package sk.tuke.gamestudio.service;
import java.util.Date;

public class Score {
    private String game;
    private String player;
    private int score;
    private Date playedOn;

    public Score(String game, String player, int score) {
        this.game = game; this.player = player;
        this.score = score; this.playedOn = new Date();
    }
    public Score(String game, String player, int score, Date playedOn) {
        this.game = game; this.player = player;
        this.score = score; this.playedOn = playedOn;
    }

    public String getGame()   { return game; }
    public String getPlayer() { return player; }
    public int getScore()     { return score; }
    public Date getPlayedOn() { return playedOn; }
}