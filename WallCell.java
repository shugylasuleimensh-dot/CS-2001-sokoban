package sokoban.model;

public class WallCell extends Cell {
    public WallCell(Position position) {
        super(position);
    }

    @Override
    public boolean isPassable() {
        return false;
    }

    @Override
    public char getBaseSymbol() {
        return '#';
    }
}
