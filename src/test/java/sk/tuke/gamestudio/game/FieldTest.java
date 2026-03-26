package sk.tuke.gamestudio.game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sk.tuke.gamestudio.game.core.*;

import static org.junit.jupiter.api.Assertions.*;

public class FieldTest {
    private Field field;

    @BeforeEach
    public void setUp() {
        field = new Field(11, 23);
        System.out.println("\n[FIELD] Creating new 11x23 field...");
    }

    @Test
    public void fieldHasCorrectDimensions() {
        System.out.println("[TEST] Checking field dimensions...");
        assertEquals(11, field.getRows());
        assertEquals(23, field.getCols());
        System.out.println("[OK] Dimensions: " + field.getRows() + "x" + field.getCols());
    }

    @Test
    public void dividerColumnIsWall() {
        System.out.println("[TEST] Checking divider column is all walls...");
        int div = field.getDividerCol();
        for (int r = 0; r < field.getRows(); r++) {
            assertEquals(TileType.WALL, field.getTile(r, div).getType(),
                    "Divider col " + div + " row " + r + " should be WALL");
        }
        System.out.println("[OK] Divider column " + div + " is all walls");
    }

    @Test
    public void exitTilesExist() {
        System.out.println("[TEST] Checking exit tiles exist...");
        Tile leftExit  = field.getTile(field.getExitRow(), field.getExitColLeft());
        Tile rightExit = field.getTile(field.getExitRow(), field.getExitColRight());
        assertEquals(TileType.END, leftExit.getType(),  "Left exit should be END");
        assertEquals(TileType.END, rightExit.getType(), "Right exit should be END");
        System.out.println("[OK] Left exit at (" + field.getExitRow() + "," + field.getExitColLeft() + ")"
                + "  Right exit at (" + field.getExitRow() + "," + field.getExitColRight() + ")");
    }

    @Test
    public void playerOneStartsInLeftHalf() {
        System.out.println("[TEST] Checking player 1 starts in left half...");
        int col = field.getPlayerOne().getCol();
        assertTrue(col < field.getDividerCol());
        System.out.println("[OK] Player 1 at col " + col + " (divider=" + field.getDividerCol() + ")");
    }

    @Test
    public void playerTwoStartsInRightHalf() {
        System.out.println("[TEST] Checking player 2 starts in right half...");
        int col = field.getPlayerTwo().getCol();
        assertTrue(col > field.getDividerCol());
        System.out.println("[OK] Player 2 at col " + col + " (divider=" + field.getDividerCol() + ")");
    }

    @Test
    public void initialGameStateIsValid() {
        System.out.println("[TEST] Checking initial game state is valid...");
        GameState s = field.getState();
        assertTrue(s == GameState.PLAYING || s == GameState.FAILED || s == GameState.SOLVED);
        System.out.println("[OK] Game state: " + s);
    }

    @Test
    public void playerCannotMoveIntoWall() {
        System.out.println("[TEST] Checking player cannot move into wall...");
        Player p = field.getPlayerOne();
        if (field.getState() != GameState.PLAYING) {
            System.out.println("[SKIP] Game not in PLAYING state");
            return;
        }
        for (Direction dir : Direction.values()) {
            int nr = p.getRow() + dir.getDRow();
            int nc = p.getCol() + dir.getDCol();
            if (nr >= 0 && nr < field.getRows()
                    && nc >= 0 && nc < field.getDividerCol()
                    && field.getTile(nr, nc).getType() == TileType.WALL) {
                assertFalse(field.movePlayerOne(dir), "Should not move into wall");
                System.out.println("[OK] Cannot move " + dir + " into wall at (" + nr + "," + nc + ")");
                return;
            }
        }
        System.out.println("[SKIP] No adjacent wall found to test");
    }

    @Test
    public void borderTilesAreWalls() {
        System.out.println("[TEST] Checking all border tiles are walls...");
        for (int c = 0; c < field.getCols(); c++) {
            assertEquals(TileType.WALL, field.getTile(0, c).getType());
            assertEquals(TileType.WALL, field.getTile(field.getRows()-1, c).getType());
        }
        for (int r = 0; r < field.getRows(); r++) {
            assertEquals(TileType.WALL, field.getTile(r, 0).getType());
            assertEquals(TileType.WALL, field.getTile(r, field.getCols()-1).getType());
        }
        System.out.println("[OK] All border tiles are walls");
    }

    @Test
    public void resetRestoresValidState() {
        System.out.println("[TEST] Checking reset restores valid state...");
        field.reset();
        assertNotNull(field.getState());
        assertNotNull(field.getPlayerOne());
        assertNotNull(field.getPlayerTwo());
        System.out.println("[OK] After reset: state=" + field.getState()
                + " p1=(" + field.getPlayerOne().getRow() + "," + field.getPlayerOne().getCol() + ")"
                + " p2=(" + field.getPlayerTwo().getRow() + "," + field.getPlayerTwo().getCol() + ")");
    }

    @Test
    public void playerMoveCounterIncrements() {
        System.out.println("[TEST] Checking move counter increments...");
        if (field.getState() != GameState.PLAYING) {
            System.out.println("[SKIP] Game not in PLAYING state");
            return;
        }
        Player p = field.getPlayerOne();
        int before = p.getMoves();
        for (Direction dir : Direction.values()) {
            int nr = p.getRow() + dir.getDRow();
            int nc = p.getCol() + dir.getDCol();
            if (nr >= 0 && nr < field.getRows()
                    && nc >= 0 && nc < field.getDividerCol()
                    && field.getTile(nr, nc).isWalkable()) {
                field.movePlayerOne(dir);
                assertEquals(before + 1, p.getMoves());
                System.out.println("[OK] Moved " + dir + " — counter: " + before + " → " + p.getMoves());
                return;
            }
        }
        System.out.println("[SKIP] No valid move found");
    }
}