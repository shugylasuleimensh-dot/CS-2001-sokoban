package sokoban.logic;

import sokoban.model.GameState;
import sokoban.model.Position;
import java.util.LinkedHashSet;
import java.util.Set;

public class CornerDeadlockDetector implements DeadlockDetector {
    @Override
    public Set<Position> findDeadlockedBoxes(GameState state) {
        Set<Position> deadlocked = new LinkedHashSet<>();
        Set<Position> goals = state.getGoalPositions();

        for (Position box : state.getBoxPositions()) {
            if (goals.contains(box)) {
                continue;
            }

            int r = box.getRow();
            int c = box.getCol();

            boolean blockedUp = isBlocked(state, r - 1, c);
            boolean blockedDown = isBlocked(state, r + 1, c);
            boolean blockedLeft = isBlocked(state, r, c - 1);
            boolean blockedRight = isBlocked(state, r, c + 1);

            if ((blockedUp || blockedDown) && (blockedLeft || blockedRight)) {
                deadlocked.add(box);
            }
        }

        return deadlocked;
    }

    private boolean isBlocked(GameState state, int row, int col) {
        if (row < 0 || row >= state.getRows() || col < 0 || col >= state.getCols()) {
            return true;
        }

        return !state.getCellAt(new Position(row, col)).isPassable();
    }
}
