package sk.tuke.gamestudio.game.core;

import java.util.*;

public class Field {
    private final int rows;
    private final int cols;
    private Tile[][] tiles;
    private Player playerOne;
    private Player playerTwo;
    private GameState state;

    private int exitRow;
    private int exitColLeft;
    private int exitColRight;
    private int dividerCol;

    private final Random random;

    public Field(int rows, int cols) {
        if (rows < 5) rows = 5;
        if (cols < 11) cols = 11;
        if (rows % 2 == 0) rows++;
        if (cols % 2 == 0) cols++;
        this.rows = rows;
        this.cols = cols;
        this.random = new Random();
        this.state = GameState.PLAYING;
        initField();
    }

    private void initField() {
        // Генерируем пока расстояния не станут примерно равными (±2 шага)
        int attempts = 0;
        do {
            generateField();
            attempts++;
        } while (!isFair() && attempts < 100);
    }

    private void generateField() {
        tiles = new Tile[rows][cols];
        dividerCol = cols / 2;

        generateHalfMaze(0, dividerCol - 1);

        for (int r = 0; r < rows; r++)
            tiles[r][dividerCol] = new Tile(TileType.WALL);

        generateHalfMaze(dividerCol + 1, cols - 1);

        exitRow      = rows - 2;
        exitColLeft  = findWalkableCol(exitRow, 0, dividerCol - 1);
        exitColRight = findWalkableCol(exitRow, dividerCol + 1, cols - 1);

        tiles[exitRow][exitColLeft].setType(TileType.END);
        tiles[exitRow][exitColRight].setType(TileType.END);

        int startColLeft  = findWalkableCol(1, 0, dividerCol - 1);
        int startColRight = findWalkableCol(1, dividerCol + 1, cols - 1);

        playerOne = new Player(1, startColLeft,  "1");
        playerTwo = new Player(1, startColRight, "2");
    }

    /**
     * Проверяет что расстояние до выхода у обоих примерно одинаковое (±2 шага).
     */
    private boolean isFair() {
        int distOne = bfsDistance(
                playerOne.getRow(), playerOne.getCol(),
                exitRow, exitColLeft,
                0, dividerCol - 1);
        int distTwo = bfsDistance(
                playerTwo.getRow(), playerTwo.getCol(),
                exitRow, exitColRight,
                dividerCol + 1, cols - 1);

        if (distOne < 0 || distTwo < 0) return false; // путь не найден
        return Math.abs(distOne - distTwo) <= 2;
    }

    /**
     * BFS — считает кратчайшее расстояние от (startR,startC) до (targetR,targetC).
     * Возвращает -1 если путь не найден.
     */
    private int bfsDistance(int startR, int startC,
                            int targetR, int targetC,
                            int colMin, int colMax) {
        if (startR == targetR && startC == targetC) return 0;

        Queue<int[]> queue = new LinkedList<>();
        boolean[][] visited = new boolean[rows][cols];
        visited[startR][startC] = true;
        queue.add(new int[]{startR, startC, 0});

        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            int r = cur[0], c = cur[1], dist = cur[2];

            for (Direction d : Direction.values()) {
                int nr = r + d.getDRow();
                int nc = c + d.getDCol();
                if (nr >= 0 && nr < rows && nc >= colMin && nc <= colMax
                        && tiles[nr][nc].isWalkable() && !visited[nr][nc]) {
                    if (nr == targetR && nc == targetC) return dist + 1;
                    visited[nr][nc] = true;
                    queue.add(new int[]{nr, nc, dist + 1});
                }
            }
        }
        return -1;
    }

    private void generateHalfMaze(int colStart, int colEnd) {
        int localCols = colEnd - colStart + 1;

        for (int r = 0; r < rows; r++)
            for (int c = colStart; c <= colEnd; c++)
                tiles[r][c] = new Tile(TileType.WALL);

        boolean[][] visited = new boolean[rows][localCols];
        carveMaze(1, 1, visited, colStart, localCols);

        for (int r = 0; r < rows; r++) {
            tiles[r][colStart] = new Tile(TileType.WALL);
            tiles[r][colEnd]   = new Tile(TileType.WALL);
        }
        for (int c = colStart; c <= colEnd; c++) {
            tiles[0][c]      = new Tile(TileType.WALL);
            tiles[rows-1][c] = new Tile(TileType.WALL);
        }
    }

    private void carveMaze(int r, int c, boolean[][] visited,
                           int colStart, int localCols) {
        visited[r][c] = true;
        tiles[r][c + colStart] = new Tile(TileType.PATH);

        int[][] dirs = {{0,2},{0,-2},{2,0},{-2,0}};
        shuffleArray(dirs);

        for (int[] dir : dirs) {
            int nr = r + dir[0];
            int nc = c + dir[1];
            if (nr > 0 && nr < rows-1 && nc > 0 && nc < localCols-1
                    && !visited[nr][nc]) {
                tiles[r + dir[0]/2][(c + dir[1]/2) + colStart] =
                        new Tile(TileType.PATH);
                carveMaze(nr, nc, visited, colStart, localCols);
            }
        }
    }

    private void shuffleArray(int[][] arr) {
        for (int i = arr.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int[] tmp = arr[i]; arr[i] = arr[j]; arr[j] = tmp;
        }
    }

    private int findWalkableCol(int row, int colStart, int colEnd) {
        for (int c = colStart + 1; c < colEnd; c++)
            if (tiles[row][c] != null && tiles[row][c].isWalkable()) return c;
        return colStart + 1;
    }

    // ---- Movement ----

    public boolean movePlayerOne(Direction dir) {
        if (state != GameState.PLAYING) return false;
        boolean moved = movePlayer(playerOne, dir, 0, dividerCol - 1);
        if (moved) {
            updateState();
            if (state == GameState.PLAYING) moveOpponent();
        }
        return moved;
    }

    private static final double AI_MISTAKE_CHANCE = 0.35;

    public void moveOpponent() {
        if (state != GameState.PLAYING) return;

        Direction next;

        if (random.nextDouble() < AI_MISTAKE_CHANCE) {
            next = randomValidDirection(playerTwo, dividerCol + 1, cols - 1);
        } else {
            next = bfsNextStep(playerTwo, exitRow, exitColRight,
                    dividerCol + 1, cols - 1);
        }

        if (next != null) {
            movePlayer(playerTwo, next, dividerCol + 1, cols - 1);
            updateState();
        }
    }

    private Direction randomValidDirection(Player player, int colMin, int colMax) {
        List<Direction> valid = new ArrayList<>();
        for (Direction d : Direction.values()) {
            int nr = player.getRow() + d.getDRow();
            int nc = player.getCol() + d.getDCol();
            if (nr >= 0 && nr < rows && nc >= colMin && nc <= colMax
                    && tiles[nr][nc].isWalkable()) {
                valid.add(d);
            }
        }
        if (valid.isEmpty()) return null;
        return valid.get(random.nextInt(valid.size()));
    }

    private boolean movePlayer(Player player, Direction dir,
                               int colMin, int colMax) {
        int newRow = player.getRow() + dir.getDRow();
        int newCol = player.getCol() + dir.getDCol();
        if (newRow < 0 || newRow >= rows) return false;
        if (newCol < colMin || newCol > colMax) return false;
        if (!tiles[newRow][newCol].isWalkable()) return false;
        player.setPosition(newRow, newCol);
        return true;
    }

    private void updateState() {
        if (playerTwo.getRow() == exitRow
                && playerTwo.getCol() == exitColRight) {
            state = GameState.FAILED;
        } else if (playerOne.getRow() == exitRow
                && playerOne.getCol() == exitColLeft) {
            state = GameState.SOLVED;
        }
    }

    private Direction bfsNextStep(Player player, int targetRow, int targetCol,
                                  int colMin, int colMax) {
        int startR = player.getRow();
        int startC = player.getCol();
        if (startR == targetRow && startC == targetCol) return null;

        Queue<int[]> queue = new LinkedList<>();
        boolean[][] visited = new boolean[rows][cols];
        visited[startR][startC] = true;

        for (Direction d : Direction.values()) {
            int nr = startR + d.getDRow();
            int nc = startC + d.getDCol();
            if (nr >= 0 && nr < rows && nc >= colMin && nc <= colMax
                    && tiles[nr][nc].isWalkable() && !visited[nr][nc]) {
                visited[nr][nc] = true;
                if (nr == targetRow && nc == targetCol) return d;
                queue.add(new int[]{nr, nc, d.ordinal()});
            }
        }

        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            int r = cur[0], c = cur[1], firstDir = cur[2];
            for (Direction d : Direction.values()) {
                int nr = r + d.getDRow();
                int nc = c + d.getDCol();
                if (nr >= 0 && nr < rows && nc >= colMin && nc <= colMax
                        && tiles[nr][nc].isWalkable() && !visited[nr][nc]) {
                    visited[nr][nc] = true;
                    if (nr == targetRow && nc == targetCol)
                        return Direction.values()[firstDir];
                    queue.add(new int[]{nr, nc, firstDir});
                }
            }
        }
        return null;
    }

    // ---- Getters ----

    public Tile getTile(int row, int col) { return tiles[row][col]; }
    public int getRows() { return rows; }
    public int getCols() { return cols; }
    public Player getPlayerOne() { return playerOne; }
    public Player getPlayerTwo() { return playerTwo; }
    public GameState getState() { return state; }
    public int getDividerCol() { return dividerCol; }
    public int getExitRow() { return exitRow; }
    public int getExitColLeft() { return exitColLeft; }
    public int getExitColRight() { return exitColRight; }

    public void reset() {
        state = GameState.PLAYING;
        initField();
    }
}