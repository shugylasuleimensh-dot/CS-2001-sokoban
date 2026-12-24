package sokoban.logic;

import sokoban.model.Direction;
import sokoban.model.GameState;
import sokoban.model.Position;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PushCommand implements GameCommand {
    private final Direction direction;
    private Position previousPlayerPos;
    private List<Position> boxChain;

    public PushCommand(Direction direction) {
        this.direction = Objects.requireNonNull(direction);
    }

    @Override
    public boolean execute(GameState state) {
        Position currentPlayer = state.getPlayerPosition();
        Position nextBoxPos = currentPlayer.translate(direction);
        if (!state.isInside(nextBoxPos) || !state.hasBoxAt(nextBoxPos)) {
            return false;
        }

        List<Position> chain = new ArrayList<>();
        Position position = nextBoxPos;
        while (state.isInside(position) && state.hasBoxAt(position)) {
            chain.add(position);
            Position next = position.translate(direction);
            if (!state.isInside(next) || !state.canBoxEnter(position, next)) {
                return false;
            }
            position = next;
        }

        if (!state.isInside(position)
                || !state.canBoxEnter(chain.get(chain.size() - 1), position)) {
            return false;
        }

        this.previousPlayerPos = currentPlayer;
        this.boxChain = chain;
        for (int i = chain.size() - 1; i >= 0; i--) {
            Position from = chain.get(i);
            state.moveBox(from, from.translate(direction));
        }
        state.setPlayerPosition(nextBoxPos);
        state.incrementMoveCount();
        return true;
    }

    @Override
    public void undo(GameState state) {
        if (previousPlayerPos == null || boxChain == null) {
            return;
        }

        state.setPlayerPosition(previousPlayerPos);
        for (Position from : boxChain) {
            state.moveBox(from.translate(direction), from);
        }
        state.decrementMoveCount();

        previousPlayerPos = null;
        boxChain = null;
    }
}
