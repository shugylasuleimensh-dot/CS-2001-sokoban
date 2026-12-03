package sokoban.logic;

import sokoban.model.Direction;
import sokoban.model.GameState;
import sokoban.model.Position;
import java.util.Objects;

public class PushCommand implements GameCommand {
    private final Direction direction;
    private Position previousPlayerPos;
    private Position boxFrom;
    private Position boxTo;

    public PushCommand(Direction direction) {
        this.direction = Objects.requireNonNull(direction);
    }

    @Override
    public boolean execute(GameState state) {
        Position currentPlayer = state.getPlayerPosition();
        Position nextBoxPos = currentPlayer.translate(direction);
        Position beyondBoxPos = nextBoxPos.translate(direction);

        if (!state.isInside(nextBoxPos) || !state.hasBoxAt(nextBoxPos)) {
            return false;
        }

        if (!state.isInside(beyondBoxPos)
                || !state.getCellAt(beyondBoxPos).isPassable()
                || state.hasBoxAt(beyondBoxPos)) {
            return false;
        }

        this.previousPlayerPos = currentPlayer;
        this.boxFrom = nextBoxPos;
        this.boxTo = beyondBoxPos;

        state.moveBox(boxFrom, boxTo);
        state.setPlayerPosition(nextBoxPos);
        state.incrementMoveCount();
        return true;
    }

    @Override
    public void undo(GameState state) {
        if (previousPlayerPos == null || boxFrom == null || boxTo == null) {
            return;
        }

        state.setPlayerPosition(previousPlayerPos);
        state.moveBox(boxTo, boxFrom);
        state.decrementMoveCount();

        previousPlayerPos = null;
        boxFrom = null;
        boxTo = null;
    }
}
