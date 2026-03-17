package sk.tuke.gamestudio.game.consoleui;

import sk.tuke.gamestudio.game.core.*;
import sk.tuke.gamestudio.service.*;

import java.util.List;
import java.util.Scanner;
import java.util.regex.Pattern;

public class ConsoleUI {
    private Field field;
    private Scanner scanner;
    private ScoreService scoreService;
    private CommentService commentService;
    private RatingService ratingService;
    private String playerName;

    private static final Pattern QUIT_PATTERN = Pattern.compile("[xXqQ]");

    public ConsoleUI() {
        this.scanner = new Scanner(System.in);
    }

    public ConsoleUI(ScoreService scoreService,
                     CommentService commentService,
                     RatingService ratingService) {
        this.scanner = new Scanner(System.in);
        this.scoreService = scoreService;
        this.commentService = commentService;
        this.ratingService = ratingService;
    }

    public void play(Field field) {
        this.field = field;
        System.out.print("Enter your name: ");
        playerName = scanner.nextLine().trim();
        if (playerName.isEmpty()) playerName = "Player";

        printHelp();

        do {
            show();
            handleInput();
        } while (field.getState() == GameState.PLAYING);

        show();
        handleEndGame();
    }

    public void show() {
        System.out.println();
        int rows = field.getRows();
        int cols = field.getCols();
        Player p1 = field.getPlayerOne();
        Player p2 = field.getPlayerTwo();

        // Заголовок колонок
        System.out.print("   ");
        for (int c = 0; c < cols; c++) System.out.printf("%2d", c);
        System.out.println();

        for (int r = 0; r < rows; r++) {
            System.out.printf("%2d ", r);
            for (int c = 0; c < cols; c++) {
                if (r == p1.getRow() && c == p1.getCol()) {
                    System.out.print(" \u001B[32m1\u001B[0m"); // зелёный
                } else if (r == p2.getRow() && c == p2.getCol()) {
                    System.out.print(" \u001B[31m2\u001B[0m"); // красный
                } else {
                    Tile tile = field.getTile(r, c);
                    String sym = tile.toString();
                    switch (sym) {
                        case "#": System.out.print(" \u001B[90m#\u001B[0m"); break;
                        case "E": System.out.print(" \u001B[33mE\u001B[0m"); break;
                        default:  System.out.print(" " + sym); break;
                    }
                }
            }
            System.out.println();
        }

        System.out.printf("%nPlayer 1 (\u001B[32m1\u001B[0m) moves: %d"
            + "  |  Opponent (\u001B[31m2\u001B[0m) moves: %d%n",
            p1.getMoves(), p2.getMoves());
    }


    public void handleInput() {
        System.out.print("\nMove [WASD/8264] | [S]cores"
            + " | [C] comment | [R1-5] rating | [X] quit: ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) return;

        // Выход
        if (QUIT_PATTERN.matcher(input).matches()) {
            System.out.println("Bye!"); System.exit(0);
        }

        // Сервисы
        if (input.equalsIgnoreCase("s")) {
            showScores(); return;
        }
        if (input.toLowerCase().startsWith("c") && input.length() > 1) {
            addComment(input.substring(1).trim()); return;
        }
        if (input.matches("[rR][1-5]")) {
            addRating(Integer.parseInt(input.substring(1))); return;
        }

        // Движение
        Direction dir = parseDirection(input);
        if (dir != null) {
            if (!field.movePlayerOne(dir))
                System.out.println("Can't move that way!");
        } else {
            System.out.println("Invalid input.");
        }
    }

    private Direction parseDirection(String input) {
        char ch = Character.toLowerCase(input.charAt(0));
        switch (ch) {
            case 'w': case '8': return Direction.UP;
            case 's': case '2': return Direction.DOWN;
            case 'a': case '4': return Direction.LEFT;
            case 'd': case '6': return Direction.RIGHT;
            default: return null;
        }
    }


    private void handleEndGame() {
        if (field.getState() == GameState.SOLVED) {
            System.out.println("\n\u001B[32m*** YOU WIN! ***\u001B[0m");
            int score = Math.max(0, 1000 - field.getPlayerOne().getMoves() * 10);
            System.out.println("Score: " + score);
            if (scoreService != null) {
                scoreService.addScore(new Score("maze", playerName, score));
                System.out.println("Score saved!");
            }
        } else {
            System.out.println("\n\u001B[31m*** YOU LOSE! Opponent was faster ***\u001B[0m");
        }

        showScores();

        System.out.print("\nPlay again? (Y/N): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
            field.reset();
            play(field);
        }
    }


    private void showScores() {
        if (scoreService == null) {
            System.out.println("[Score service not available]"); return;
        }
        List<Score> scores = scoreService.getTopScores("maze");
        System.out.println("\n--- TOP SCORES ---");
        if (scores.isEmpty()) { System.out.println("No scores yet."); }
        else {
            int i = 1;
            for (Score s : scores)
                System.out.printf("%2d. %-15s %5d pts%n",
                    i++, s.getPlayer(), s.getScore());
        }
        System.out.println("------------------");
    }

    private void addComment(String text) {
        if (commentService == null) {
            System.out.println("[Comment service not available]"); return;
        }
        commentService.addComment(new Comment("maze", playerName, text));
        System.out.println("Comment saved!");
        commentService.getComments("maze").forEach(c ->
            System.out.printf("[%s] %s: %s%n",
                c.getCommentedOn(), c.getPlayer(), c.getComment()));
    }

    private void addRating(int stars) {
        if (ratingService == null) {
            System.out.println("[Rating service not available]"); return;
        }
        ratingService.setRating(new Rating("maze", playerName, stars));
        System.out.printf("Rating %d/5 saved! Average: %.1f%n",
            stars, ratingService.getAverageRating("maze"));
    }

    private void printHelp() {
        System.out.println("\n=== MAZE RACE ===");
        System.out.println("You (\u001B[32m1\u001B[0m) LEFT half"
            + " vs Opponent (\u001B[31m2\u001B[0m) RIGHT half");
        System.out.println("Reach EXIT (\u001B[33mE\u001B[0m) first!");
        System.out.println("Controls: WASD or 8/4/2/6");
        System.out.println("=================\n");
    }
}