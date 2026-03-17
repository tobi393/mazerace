package sk.tuke.gamestudio.service;

import java.util.Date;

public class Comment {
    private String game, player, comment;
    private Date commentedOn;

    public Comment(String game, String player, String comment) {
        this.game = game; this.player = player;
        this.comment = comment; this.commentedOn = new Date();
    }
    public Comment(String game, String player, String comment, Date commentedOn) {
        this.game = game; this.player = player;
        this.comment = comment; this.commentedOn = commentedOn;
    }
    public String getGame()        { return game; }
    public String getPlayer()      { return player; }
    public String getComment()     { return comment; }
    public Date getCommentedOn()   { return commentedOn; }
}