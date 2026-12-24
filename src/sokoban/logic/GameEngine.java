package sokoban.logic;

import sokoban.model.Direction;
import sokoban.model.GameState;
import sokoban.model.Position;
import java.util.Objects;
import java.util.Set;

public class GameEngine {
    private final GameState state;
    private DeadlockDetector deadlockDetector;

    public GameEngine(GameState state, DeadlockDetector deadlockDetector) {
        this.state = Objects.requireNonNull(state);
        this.deadlockDetector = Objects.requireNonNull(deadlockDetector);
    }

    public GameState getState() {
        return state;
    }

    public void setDeadlockDetector(DeadlockDetector deadlockDetector) {
        this.deadlockDetector = Objects.requireNonNull(deadlockDetector);
    }

    public boolean move(Direction direction) {
        if (direction == null || state.isWon()) {
            return false;
        }

        try {
            Position nextPos = state.getPlayerPosition().translate(direction);

            GameCommand command = state.isInside(nextPos) && state.hasBoxAt(nextPos)
                    ? new PushCommand(direction)
                    : new MoveCommand(direction);

            Position playerBefore = state.getPlayerPosition();
            Set<Position> boxesBefore = Set.copyOf(state.getBoxPositions());
            Set<Position> gravityBoxesBefore = Set.copyOf(state.getGravityBoxPositions());
            Set<Position> supportBoxesBefore = Set.copyOf(state.getSupportBoxPositions());
            int movesBefore = state.getMoveCount();
            if (command.execute(state)) {
                state.applyGravity();
                state.pushCommand(new TurnCommand(
                        playerBefore, boxesBefore, gravityBoxesBefore,
                        supportBoxesBefore, movesBefore));
                return true;
            }
        } catch (IllegalArgumentException ignored) {
            // Translating at the top or left edge must be a blocked move.
        }
        return false;
    }

    public boolean undo() {
        GameCommand last = state.popCommand();

        if (last == null) {
            return false;
        }

        last.undo(state);
        return true;
    }

    public Set<Position> getDeadlockedBoxes() {
        return deadlockDetector.findDeadlockedBoxes(state);
    }

    
    public boolean isLevelCompleted() {
        return state.isWon();
    }

    public void restart() {
        state.restart();
    }

}
