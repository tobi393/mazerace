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

    public enum Difficulty {
        EASY  (9,  15, 60, 120),
        MEDIUM(11, 23, 35, 90),
        HARD  (15, 31, 10, 60);
        public final int rows, cols, aiMistakePct, timeLimit;
        Difficulty(int r, int c, int m, int t) { rows=r; cols=c; aiMistakePct=m; timeLimit=t; }
    }

    // Available CSS themes — each maps to /css/theme-{name}.css
    public enum Theme {
        DARK("Dark KPI"),
        LIGHT("Light"),
        CYBERPUNK("Cyberpunk");
        public final String label;
        Theme(String l) { this.label = l; }
    }

    @Autowired private ScoreService   scoreService;
    @Autowired private CommentService commentService;
    @Autowired private RatingService  ratingService;
    @Autowired private AuthController authController;

    private Field      field;
    private String     message     = "";
    private Integer    myRating    = null;
    private Difficulty difficulty  = Difficulty.MEDIUM;
    private boolean    timedMode   = false;
    private long       gameStartMs = 0;
    private boolean    timeExpired = false;
    private Theme      theme       = Theme.DARK;

    private String getPlayerName() {
        if (authController.isLoggedIn())
            return authController.getLoggedUser().getUsername();
        return "Guest";
    }

    private void startNewGame() {
        field       = new Field(difficulty.rows, difficulty.cols, difficulty.aiMistakePct);
        gameStartMs = System.currentTimeMillis();
        timeExpired = false;
        message     = "";
    }

    private void ensureField() {
        if (field == null) startNewGame();
    }

    private int secondsLeft() {
        if (!timedMode || field == null || field.getState() != GameState.PLAYING) return -1;
        return (int) Math.max(0, difficulty.timeLimit - (System.currentTimeMillis() - gameStartMs) / 1000);
    }

    // ------------------------------------------------------------------ //
    @RequestMapping("/maze")
    public String maze(
            @RequestParam(value = "action",     required = false) String action,
            @RequestParam(value = "comment",    required = false) String comment,
            @RequestParam(value = "rating",     required = false) String rating,
            @RequestParam(value = "scorePage",  required = false, defaultValue = "0") int scorePage,
            @RequestParam(value = "difficulty", required = false) String diffParam,
            @RequestParam(value = "timed",      required = false) String timedParam,
            @RequestParam(value = "theme",      required = false) String themeParam,
            Model model) {

        // Must be logged in
        if (!authController.isLoggedIn())
            return "redirect:/login";

        ensureField();

        // Theme switch
        if (themeParam != null) {
            try { theme = Theme.valueOf(themeParam.toUpperCase()); } catch (Exception ignored) {}
        }

        // Difficulty change
        if (diffParam != null) {
            try {
                Difficulty d = Difficulty.valueOf(diffParam.toUpperCase());
                if (d != difficulty) { difficulty = d; startNewGame(); }
            } catch (Exception ignored) {}
        }

        // Timed mode toggle
        if (timedParam != null) {
            timedMode = Boolean.parseBoolean(timedParam);
            startNewGame();
        }

        // Time expiry check
        if (timedMode && field.getState() == GameState.PLAYING && secondsLeft() == 0 && !timeExpired) {
            timeExpired = true;
            message = "⏰ Time's up! You LOSE!";
        }

        // Actions
        if (action != null) {
            if (action.equals("new")) {
                startNewGame();
                message = "New game started!";
            } else if (!timeExpired) {
                switch (action) {
                    case "up":    handleMove(Direction.UP);    break;
                    case "down":  handleMove(Direction.DOWN);  break;
                    case "left":  handleMove(Direction.LEFT);  break;
                    case "right": handleMove(Direction.RIGHT); break;
                    case "comment":
                        if (comment != null && !comment.trim().isEmpty()) {
                            commentService.addComment(new Comment("maze", getPlayerName(), comment.trim()));
                            message = "Comment saved!";
                        }
                        break;
                    case "rate":
                        if (rating != null && rating.matches("[1-5]")) {
                            int stars = Integer.parseInt(rating);
                            ratingService.setRating(new Rating("maze", getPlayerName(), stars));
                            myRating = stars;
                            message = "Rating saved!";
                        }
                        break;
                }
            }
        }

        // Scores + pagination
        List<Score> allScores = getTopScores();
        int totalPages = allScores.isEmpty() ? 1 : (int) Math.ceil((double) allScores.size() / PAGE_SIZE);
        if (scorePage < 0) scorePage = 0;
        if (scorePage >= totalPages) scorePage = totalPages - 1;
        int from = scorePage * PAGE_SIZE;
        int to   = Math.min(from + PAGE_SIZE, allScores.size());
        List<Score> pageScores = allScores.isEmpty() ? Collections.emptyList() : allScores.subList(from, to);

        int myRank = 0;
        String pName = getPlayerName();
        for (int i = 0; i < allScores.size(); i++) {
            if (allScores.get(i).getPlayer().equals(pName)) { myRank = i + 1; break; }
        }

        if (field.getState() == GameState.SOLVED && myRank > 0
                && action != null && List.of("up","down","left","right").contains(action)) {
            scorePage  = (myRank - 1) / PAGE_SIZE;
            from       = scorePage * PAGE_SIZE;
            to         = Math.min(from + PAGE_SIZE, allScores.size());
            pageScores = allScores.subList(from, to);
        }

        model.addAttribute("htmlField",   getHtmlField());
        model.addAttribute("state",       timeExpired ? "FAILED" : field.getState().name());
        model.addAttribute("playerName",  pName);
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
        model.addAttribute("difficulty",  difficulty.name());
        model.addAttribute("timedMode",   timedMode);
        model.addAttribute("timeLimit",   difficulty.timeLimit);
        model.addAttribute("secondsLeft", secondsLeft());
        model.addAttribute("timeExpired", timeExpired);
        model.addAttribute("playing",     !timeExpired && field.getState() == GameState.PLAYING);
        model.addAttribute("theme",       theme.name());
        model.addAttribute("themes",      Theme.values());

        message = "";
        return "maze";
    }

    private void handleMove(Direction dir) {
        if (field.getState() != GameState.PLAYING) { message = "Game over! Start a new game."; return; }
        field.movePlayerOne(dir);
        GameState st = field.getState();
        if (st == GameState.SOLVED) {
            int dist = field.getExitRow();
            int timeBonus = timedMode ? secondsLeft() * 5 : 0;
            int score = Math.max(100, 1000 - (field.getPlayerOne().getMoves() - dist) * 15 + timeBonus);
            scoreService.addScore(new Score("maze", getPlayerName(), score));
            message = "🎉 You WIN! Score: " + score + " pts" + (timeBonus > 0 ? " (+" + timeBonus + " time bonus)" : "");
        } else if (st == GameState.FAILED) {
            message = "😞 You LOSE! The opponent reached the exit first.";
        }
    }

    public String getHtmlField() {
        if (field == null) return "";
        int rows = field.getRows(), cols = field.getCols();
        Player p1 = field.getPlayerOne(), p2 = field.getPlayerTwo();
        StringBuilder sb = new StringBuilder("<table class='maze-table'>\n");
        for (int r = 0; r < rows; r++) {
            sb.append("<tr>");
            for (int c = 0; c < cols; c++) {
                String css, content = "&nbsp;";
                if      (r == p1.getRow() && c == p1.getCol()) { css = "cell player1"; content = "●"; }
                else if (r == p2.getRow() && c == p2.getCol()) { css = "cell player2"; content = "●"; }
                else {
                    switch (field.getTile(r, c).getType()) {
                        case WALL:    css = "cell wall";    break;
                        case END:     css = "cell exit";    content = "⬡"; break;
                        case DIVIDER: css = "cell divider"; break;
                        default:      css = "cell path";    break;
                    }
                }
                sb.append("<td class='").append(css).append("'>").append(content).append("</td>");
            }
            sb.append("</tr>\n");
        }
        return sb.append("</table>").toString();
    }

    private List<Score>   getTopScores() { try { return scoreService.getTopScores("maze"); }   catch (Exception e) { return Collections.emptyList(); } }
    private List<Comment> getComments()  { try { return commentService.getComments("maze"); }  catch (Exception e) { return Collections.emptyList(); } }
    private double        getAvgRating() { try { return ratingService.getAverageRating("maze"); } catch (Exception e) { return 0.0; } }
}