package sokoban.io;

import java.util.Objects;
import sokoban.model.GameState;

public class Level {
    private final String title;
    private final GameState state;

    public Level(String title, GameState state) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Level title must not be empty");
        }
        this.title = title.trim();
        this.state = Objects.requireNonNull(state, "state must not be null");
    }

    public String getTitle() {
        return title;
    }

    public GameState getState() {
        return state;
    }

    public GameState getGameState() {
        return state;
    }
}
