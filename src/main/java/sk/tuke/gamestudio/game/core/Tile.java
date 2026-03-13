package sk.tuke.gamestudio.game.core;

public class Tile {
    private TileType type;

    public Tile(TileType type) {
        this.type = type;
    }

    public TileType getType() { return type; }
    public void setType(TileType type) { this.type = type; }

    public boolean isWalkable() {
        return type != TileType.WALL && type != TileType.DIVIDER;
    }

    @Override
    public String toString() {
        switch (type) {
            case WALL:    return "#";
            case PATH:    return " ";
            case START_A: return "A";
            case START_B: return "B";
            case END:     return "E";
            case DIVIDER: return "|";
            default:      return "?";
        }
    }
}