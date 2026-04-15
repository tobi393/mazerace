package sk.tuke.gamestudio.service;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@NamedQuery(
    name  = "Comment.getComments",
    query = "SELECT c FROM Comment c WHERE c.game = :game ORDER BY c.commentedOn DESC"
)
@NamedQuery(
    name  = "Comment.reset",
    query = "DELETE FROM Comment"
)
public class Comment implements Serializable {

    @Id
    @GeneratedValue
    private int ident;

    private String game;
    private String player;

    @Column(length = 1000)
    private String comment;

    private Date commentedOn;

    public Comment() {}

    public Comment(String game, String player, String comment) {
        this.game        = game;
        this.player      = player;
        this.comment     = comment;
        this.commentedOn = new Date();
    }

    public Comment(String game, String player, String comment, Date commentedOn) {
        this.game        = game;
        this.player      = player;
        this.comment     = comment;
        this.commentedOn = commentedOn;
    }

    public int    getIdent()       { return ident; }
    public void   setIdent(int ident) { this.ident = ident; }
    public String getGame()        { return game; }
    public String getPlayer()      { return player; }
    public String getComment()     { return comment; }
    public Date   getCommentedOn() { return commentedOn; }

    @Override
    public String toString() {
        return "Comment{game='" + game + "', player='" + player
                + "', comment='" + comment + "', commentedOn=" + commentedOn + '}';
    }
}