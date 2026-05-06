package sk.tuke.gamestudio.server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.context.WebApplicationContext;
import sk.tuke.gamestudio.game.core.*;
import sk.tuke.gamestudio.service.*;

import java.util.Collections;
import java.util.List;

@Controller
@Scope(WebApplicationContext.SCOPE_SESSION)
public class MazeController {

    private static final int PAGE_SIZE = 5;

    @Autowired
    private ScoreService scoreService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private RatingService ratingService;

    private Field field;
    private String playerName = "Player";
    private String message = "";
    private Integer myRating = null;

    private void ensureField() {
        if (field == null) {
            field = new Field(11, 23);
        }
    }

    @RequestMapping("/maze")
    public String maze(
            @RequestParam(value = "action",    required = false) String action,
            @RequestParam(value = "player",    required = false) String player,
            @RequestParam(value = "comment",   required = false) String comment,
            @RequestParam(value = "rating",    required = false) String rating,
            @RequestParam(value = "scorePage", required = false, defaultValue = "0") int scorePage,
            Model model) {

        ensureField();

        if (player != null && !player.trim().isEmpty()) {
            playerName = player.trim();
        }

        if (action != null) {
            switch (action) {
                case "new":
                    field.reset();
                    message = "New game started!";
                    break;
                case "up":    handleMove(Direction.UP);    break;
                case "down":  handleMove(Direction.DOWN);  break;
                case "left":  handleMove(Direction.LEFT);  break;
                case "right": handleMove(Direction.RIGHT); break;
                case "comment":
                    if (comment != null && !comment.trim().isEmpty()) {
                        commentService.addComment(
                                new Comment("maze", playerName, comment.trim()));
                        message = "Comment saved!";
                    }
                    break;
                case "rate":
                    if (rating != null && rating.matches("[1-5]")) {
                        int stars = Integer.parseInt(rating);
                        ratingService.setRating(new Rating("maze", playerName, stars));
                        myRating = stars;
                        message = "Rating saved!";
                    }
                    break;
            }
        }

        // --- Scores + pagination ---
        List<Score> allScores = getTopScores();
        int totalPages = allScores.isEmpty() ? 1
                : (int) Math.ceil((double) allScores.size() / PAGE_SIZE);
        if (scorePage < 0) scorePage = 0;
        if (scorePage >= totalPages) scorePage = totalPages - 1;

        int from = scorePage * PAGE_SIZE;
        int to   = Math.min(from + PAGE_SIZE, allScores.size());
        List<Score> pageScores = allScores.isEmpty()
                ? Collections.emptyList()
                : allScores.subList(from, to);

        // Find player's best rank (first occurrence = best score, list is sorted DESC)
        int myRank = 0;
        for (int i = 0; i < allScores.size(); i++) {
            if (allScores.get(i).getPlayer().equals(playerName)) {
                myRank = i + 1;
                break;
            }
        }

        // After winning, auto-jump to the page that contains player's entry
        if (field.getState() == GameState.SOLVED && myRank > 0) {
            int myPage = (myRank - 1) / PAGE_SIZE;
            if (action != null && (action.equals("up") || action.equals("down")
                    || action.equals("left") || action.equals("right"))) {
                scorePage = myPage;
                from = scorePage * PAGE_SIZE;
                to   = Math.min(from + PAGE_SIZE, allScores.size());
                pageScores = allScores.subList(from, to);
            }
        }

        model.addAttribute("htmlField",   getHtmlField());
        model.addAttribute("state",       field.getState().name());
        model.addAttribute("playerName",  playerName);
        model.addAttribute("movesP1",     field.getPlayerOne().getMoves());
        model.addAttribute("movesP2",     field.getPlayerTwo().getMoves());
        model.addAttribute("message",     message);
        model.addAttribute("scores",      allScores);
        model.addAttribute("pageScores",  pageScores);
        model.addAttribute("scorePage",   scorePage);
        model.addAttribute("totalPages",  totalPages);
        model.addAttribute("scoreOffset", scorePage * PAGE_SIZE);
        model.addAttribute("myScoreRank", myRank);
        model.addAttribute("comments",    getComments());
        model.addAttribute("avgRating",   getAvgRating());
        model.addAttribute("myRating",    myRating != null ? myRating : 0);

        message = "";
        return "maze";
    }

    private void handleMove(Direction dir) {
        if (field.getState() != GameState.PLAYING) {
            message = "Game over! Start a new game.";
            return;
        }
        field.movePlayerOne(dir);

        GameState state = field.getState();
        if (state == GameState.SOLVED) {
            int distToExit = field.getExitRow();
            int score = Math.max(100,
                    1000 - (field.getPlayerOne().getMoves() - distToExit) * 15);
            scoreService.addScore(new Score("maze", playerName, score));
            message = "🎉 You WIN! Score: " + score + " pts";
        } else if (state == GameState.FAILED) {
            message = "😞 You LOSE! The opponent reached the exit first.";
        }
    }

    public String getHtmlField() {
        if (field == null) return "";

        int rows  = field.getRows();
        int cols  = field.getCols();
        Player p1 = field.getPlayerOne();
        Player p2 = field.getPlayerTwo();

        StringBuilder sb = new StringBuilder();
        sb.append("<table class='maze-table'>\n");

        for (int r = 0; r < rows; r++) {
            sb.append("<tr>");
            for (int c = 0; c < cols; c++) {
                String css;
                String content = "&nbsp;";

                if (r == p1.getRow() && c == p1.getCol()) {
                    css = "cell player1"; content = "1";
                } else if (r == p2.getRow() && c == p2.getCol()) {
                    css = "cell player2"; content = "2";
                } else {
                    Tile tile = field.getTile(r, c);
                    switch (tile.getType()) {
                        case WALL:    css = "cell wall";    break;
                        case PATH:    css = "cell path";    break;
                        case END:     css = "cell exit";    content = "E"; break;
                        case DIVIDER: css = "cell divider"; break;
                        default:      css = "cell path";    break;
                    }
                }
                sb.append("<td class='").append(css).append("'>")
                  .append(content).append("</td>");
            }
            sb.append("</tr>\n");
        }
        sb.append("</table>");
        return sb.toString();
    }

    private List<Score> getTopScores() {
        try { return scoreService.getTopScores("maze"); }
        catch (Exception e) { return Collections.emptyList(); }
    }

    private List<Comment> getComments() {
        try { return commentService.getComments("maze"); }
        catch (Exception e) { return Collections.emptyList(); }
    }

    private double getAvgRating() {
        try { return ratingService.getAverageRating("maze"); }
        catch (Exception e) { return 0.0; }
    }
}