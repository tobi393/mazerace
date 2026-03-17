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
    }

    @Test
    public void fieldHasCorrectDimensions() {
        assertEquals(11, field.getRows());
        assertEquals(23, field.getCols());
    }

    @Test
    public void dividerColumnIsWall() {
        int div = field.getDividerCol();
        for (int r = 0; r < field.getRows(); r++) {
            assertEquals(TileType.WALL, field.getTile(r, div).getType(),
                "Divider col " + div + " row " + r + " should be WALL");
        }
    }

    @Test
    public void exitTilesExist() {
        Tile leftExit  = field.getTile(field.getExitRow(), field.getExitColLeft());
        Tile rightExit = field.getTile(field.getExitRow(), field.getExitColRight());
        assertEquals(TileType.END, leftExit.getType(),  "Left exit should be END");
        assertEquals(TileType.END, rightExit.getType(), "Right exit should be END");
    }

    @Test
    public void playerOneStartsInLeftHalf() {
        assertTrue(field.getPlayerOne().getCol() < field.getDividerCol());
    }

    @Test
    public void playerTwoStartsInRightHalf() {
        assertTrue(field.getPlayerTwo().getCol() > field.getDividerCol());
    }

    @Test
    public void initialGameStateIsValid() {
        GameState s = field.getState();
        assertTrue(s == GameState.PLAYING || s == GameState.FAILED
                || s == GameState.SOLVED);
    }

    @Test
    public void playerCannotMoveIntoWall() {
        Player p = field.getPlayerOne();
        if (field.getState() != GameState.PLAYING) return;
        for (Direction dir : Direction.values()) {
            int nr = p.getRow() + dir.getDRow();
            int nc = p.getCol() + dir.getDCol();
            if (nr >= 0 && nr < field.getRows()
                    && nc >= 0 && nc < field.getDividerCol()
                    && field.getTile(nr, nc).getType() == TileType.WALL) {
                assertFalse(field.movePlayerOne(dir),
                    "Should not move into wall");
                break;
            }
        }
    }

    @Test
    public void borderTilesAreWalls() {
        for (int c = 0; c < field.getCols(); c++) {
            assertEquals(TileType.WALL, field.getTile(0, c).getType());
            assertEquals(TileType.WALL,
                field.getTile(field.getRows()-1, c).getType());
        }
        for (int r = 0; r < field.getRows(); r++) {
            assertEquals(TileType.WALL, field.getTile(r, 0).getType());
            assertEquals(TileType.WALL,
                field.getTile(r, field.getCols()-1).getType());
        }
    }

    @Test
    public void resetRestoresValidState() {
        field.reset();
        assertNotNull(field.getState());
        assertNotNull(field.getPlayerOne());
        assertNotNull(field.getPlayerTwo());
    }

    @Test
    public void playerMoveCounterIncrements() {
        if (field.getState() != GameState.PLAYING) return;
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
                return;
            }
        }
    }
}
