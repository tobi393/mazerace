package sk.tuke.gamestudio.game;

import sk.tuke.gamestudio.game.consoleui.ConsoleUI;
import sk.tuke.gamestudio.game.core.Field;

public class Maze {
    public static void main(String[] args) {
        // 21 строка × 43 колонки → два лабиринта по ~21×21
        Field field = new Field(21, 43);
        ConsoleUI ui = new ConsoleUI();
        ui.play(field);
    }
}