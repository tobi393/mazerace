package sk.tuke.gamestudio.service;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "game_user",
       uniqueConstraints = @UniqueConstraint(columnNames = "username"))
@NamedQuery(name  = "User.findByUsername",
            query = "SELECT u FROM GameUser u WHERE u.username = :username")
public class GameUser implements Serializable {

    @Id
    @GeneratedValue
    private int id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private Date registeredOn;

    public GameUser() {}

    public GameUser(String username, String passwordHash) {
        this.username     = username;
        this.passwordHash = passwordHash;
        this.registeredOn = new Date();
    }

    public int    getId()           { return id; }
    public String getUsername()     { return username; }
    public String getPasswordHash() { return passwordHash; }
    public Date   getRegisteredOn() { return registeredOn; }
}