package sk.tuke.gamestudio.game;

import sk.tuke.gamestudio.game.consoleui.ConsoleUI;
import sk.tuke.gamestudio.game.core.Field;
import sk.tuke.gamestudio.service.*;

public class Maze {
    public static void main(String[] args) {
        DatabaseInitializer.init("design/init.sql");

        //сервисы
        ScoreService scoreService     = new ScoreServiceJDBC();
        CommentService commentService = new CommentServiceJDBC();
        RatingService ratingService   = new RatingServiceJDBC();

        //игра
        Field field = new Field(11, 23);
        ConsoleUI ui = new ConsoleUI(scoreService, commentService, ratingService);
        ui.play(field);
    }
}