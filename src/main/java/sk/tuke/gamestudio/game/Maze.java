package sk.tuke.gamestudio.game;

import sk.tuke.gamestudio.game.consoleui.ConsoleUI;
import sk.tuke.gamestudio.game.core.Field;
import sk.tuke.gamestudio.service.*;

public class Maze {
    public static void main(String[] args) {
        // Инициализировать БД из SQL файла
        DatabaseInitializer.init("design/init.sql");

        // Создать сервисы
        ScoreService scoreService     = new ScoreServiceJDBC();
        CommentService commentService = new CommentServiceJDBC();
        RatingService ratingService   = new RatingServiceJDBC();

        // Запустить игру
        Field field = new Field(21, 43);
        ConsoleUI ui = new ConsoleUI(scoreService, commentService, ratingService);
        ui.play(field);
    }
}