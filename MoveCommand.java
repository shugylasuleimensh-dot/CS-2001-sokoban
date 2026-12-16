package sokoban.logic;

import sokoban.model.Direction;
import sokoban.model.FloorCell;
import sokoban.model.GameState;
import sokoban.model.Position;
import java.util.Objects;

public class MoveCommand implements GameCommand {
    private final Direction direction;
    private Position previousPlayerPos;

    public MoveCommand(Direction direction) {
        this.direction = Objects.requireNonNull(direction);
    }

    @Override
    public boolean execute(GameState state) {
        Position current = state.getPlayerPosition();
        Position target = current.translate(direction);

        if (!state.isInside(target) || !state.getCellAt(target).isPassable() || state.hasBoxAt(target)) {
            return false;
        }
        if (state.getCellAt(target) instanceof FloorCell
                && ((FloorCell) state.getCellAt(target)).isUpwardEntryOnly()
                && direction != Direction.UP) {
            return false;
        }

        this.previousPlayerPos = current;
        state.setPlayerPosition(target);
        state.incrementMoveCount();
        return true;
    }

    @Override
    public void undo(GameState state) {
        if (previousPlayerPos == null) {
            return;
        }

        state.setPlayerPosition(previousPlayerPos);
        state.decrementMoveCount();
        previousPlayerPos = null;
    }
}
