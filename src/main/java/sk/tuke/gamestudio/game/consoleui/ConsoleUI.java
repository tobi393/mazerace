package sk.tuke.gamestudio.game.consoleui;

import sk.tuke.gamestudio.game.core.*;
import sk.tuke.gamestudio.service.*;

import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private Field field;
    private Scanner scanner;
    private ScoreService scoreService;
    private CommentService commentService;
    private RatingService ratingService;
    private String playerName;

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

    //Игровой цикл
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

    //Отрисовка поля
    public void show() {
        System.out.println();
        int rows = field.getRows();
        int cols = field.getCols();
        Player p1 = field.getPlayerOne();
        Player p2 = field.getPlayerTwo();

        System.out.print("   ");
        for (int c = 0; c < cols; c++) System.out.printf("%2d", c);
        System.out.println();

        for (int r = 0; r < rows; r++) {
            System.out.printf("%2d ", r);
            for (int c = 0; c < cols; c++) {
                if (r == p1.getRow() && c == p1.getCol()) {
                    System.out.print(" \u001B[32m1\u001B[0m");
                } else if (r == p2.getRow() && c == p2.getCol()) {
                    System.out.print(" \u001B[31m2\u001B[0m");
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

    //Обработка ввода во время игры
    public void handleInput() {
        System.out.println("\nMove [WASD / 8426] | [F] scores"
                + " | [V] comments | [C <text>] add comment"
                + " | [R] rating | [X] quit");
        System.out.print("> ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) return;

        String lower = input.toLowerCase();

        if (lower.equals("x") || lower.equals("q")) {
            System.out.println("Bye!");
            System.exit(0);
        }

        // Показать скоры
        if (lower.equals("f")) {
            showScores();
            return;
        }

        // Показать комментарии
        if (lower.equals("v")) {
            showComments();
            return;
        }

        // Добавить комментарий: C текст
        if (lower.startsWith("c ") && input.length() > 2) {
            addComment(input.substring(2).trim());
            return;
        }

        // Рейтинг
        if (lower.equals("r")) {
            System.out.print("Enter rating (1-5): ");
            String rInput = scanner.nextLine().trim();
            if (rInput.matches("[1-5]")) {
                addRating(Integer.parseInt(rInput));
            } else {
                System.out.println("Invalid rating. Enter a number 1-5.");
            }
            return;
        }

        // Движение
        Direction dir = parseDirection(input);
        if (dir != null) {
            if (!field.movePlayerOne(dir))
                System.out.println("Can't move that way!");
        } else {
            System.out.println("Invalid input. Type WASD to move.");
        }
    }

    private Direction parseDirection(String input) {
        if (input.isEmpty()) return null;
        char ch = Character.toLowerCase(input.charAt(0));
        switch (ch) {
            case 'w': case '8': return Direction.UP;
            case 's': case '2': return Direction.DOWN;
            case 'a': case '4': return Direction.LEFT;
            case 'd': case '6': return Direction.RIGHT;
            default: return null;
        }
    }

    //Конец игры
    private void handleEndGame() {
        if (field.getState() == GameState.SOLVED) {
            System.out.println("\n\u001B[32m╔══════════════════════╗");
            System.out.println("║     YOU WIN! 🎉      ║");
            System.out.println("╚══════════════════════╝\u001B[0m");
            int distanceToExit = field.getExitRow();
            int score = Math.max(100,
                    1000 - (field.getPlayerOne().getMoves() - distanceToExit) * 15);
            System.out.println("Your score: \u001B[33m" + score + "\u001B[0m pts"
                    + "  (moves: " + field.getPlayerOne().getMoves() + ")");
            if (scoreService != null) {
                scoreService.addScore(new Score("maze", playerName, score));
                System.out.println("Score saved!");
            }
        } else {
            System.out.println("\n\u001B[31m╔══════════════════════════════════╗");
            System.out.println("║  YOU LOSE! Opponent was faster   ║");
            System.out.println("╚══════════════════════════════════╝\u001B[0m");
        }

        showScores();
        postGameMenu();
    }

    private void postGameMenu() {
        while (true) {
            System.out.println("\n─────────────────────────────────────");
            System.out.println(" [C <text>]  Leave a comment");
            System.out.println(" [V]         View all comments");
            System.out.println(" [R]         Rate the game");
            System.out.println(" [F]         View scores");
            System.out.println(" [P]         Play again");
            System.out.println(" [X]         Exit");
            System.out.println("─────────────────────────────────────");
            System.out.print("> ");
            String input = scanner.nextLine().trim();
            String lower = input.toLowerCase();

            if (lower.equals("x") || lower.equals("q")) {
                System.out.println("Thanks for playing! Bye!");
                System.exit(0);
            }

            if (lower.equals("p")) {
                field.reset();
                play(field);
                return;
            }

            if (lower.equals("f")) {
                showScores();
                continue;
            }

            if (lower.equals("v")) {
                showComments();
                continue;
            }

            if (lower.startsWith("c ") && input.length() > 2) {
                addComment(input.substring(2).trim());
                continue;
            }

            if (lower.equals("r")) {
                System.out.print("Enter rating (1-5): ");
                String rInput = scanner.nextLine().trim();
                if (rInput.matches("[1-5]")) {
                    addRating(Integer.parseInt(rInput));
                } else {
                    System.out.println("Invalid rating. Enter a number 1-5.");
                }
                continue;
            }

            System.out.println("Unknown command.");
        }
    }

    //Сервисы

    private void showScores() {
        if (scoreService == null) {
            System.out.println("[Score service not available]");
            return;
        }
        List<Score> scores = scoreService.getTopScores("maze");
        System.out.println("\n--- TOP SCORES ---");
        if (scores.isEmpty()) {
            System.out.println("  No scores yet.");
        } else {
            int i = 1;
            for (Score s : scores)
                System.out.printf("  %2d. %-15s %5d pts%n",
                        i++, s.getPlayer(), s.getScore());
        }
        System.out.println("------------------");
    }

    private void showComments() {
        if (commentService == null) {
            System.out.println("[Comment service not available]");
            return;
        }
        List<Comment> comments = commentService.getComments("maze");
        System.out.println("\n--- COMMENTS ---");
        if (comments.isEmpty()) {
            System.out.println("  No comments yet.");
        } else {
            for (Comment c : comments)
                System.out.printf("  [%s] \u001B[36m%s\u001B[0m: %s%n",
                        c.getCommentedOn().toString().substring(0, 19),
                        c.getPlayer(),
                        c.getComment());
        }
        System.out.println("----------------");
    }

    private void addComment(String text) {
        if (commentService == null) {
            System.out.println("[Comment service not available]");
            return;
        }
        commentService.addComment(new Comment("maze", playerName, text));
        System.out.println("\u001B[32mComment saved!\u001B[0m");
    }

    private void addRating(int stars) {
        if (ratingService == null) {
            System.out.println("[Rating service not available]");
            return;
        }
        ratingService.setRating(new Rating("maze", playerName, stars));
        String starStr = "★".repeat(stars) + "☆".repeat(5 - stars);
        System.out.printf("\u001B[33m%s\u001B[0m saved! Average: %.1f/5%n", starStr, ratingService.getAverageRating("maze"));
    }

    private void printHelp() {
        System.out.println("\n\u001B[34m╔══════════════════════════════════════╗");
        System.out.println("║           MAZE RACE 🌀               ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║ You  (\u001B[32m1\u001B[0m\u001B[34m) → LEFT half                  ║");
        System.out.println("║ Enemy(\u001B[31m2\u001B[0m\u001B[34m) → RIGHT half                 ║");
        System.out.println("║ Reach EXIT (\u001B[33mE\u001B[0m\u001B[34m) before the enemy!    ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║ WASD / 8426 → move                   ║");
        System.out.println("║ F          → scores                  ║");
        System.out.println("║ V          → view comments           ║");
        System.out.println("║ C <text>   → add comment             ║");
        System.out.println("║ R          → rate the game           ║");
        System.out.println("║ X          → quit                    ║");
        System.out.println("╚══════════════════════════════════════╝\u001B[0m\n");
    }
}