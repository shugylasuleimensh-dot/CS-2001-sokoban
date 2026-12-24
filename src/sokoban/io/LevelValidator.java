package sokoban.io;

import java.util.List;

public class LevelValidator {
    private LevelValidator() {
    }

    public static void validate(String[] lines) {
        if (lines == null) {
            validate((List<String>) null);
            return;
        }
        validate(java.util.Arrays.asList(lines));
    }

    public static void validate(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("Level file is empty");
        }
        if (!lines.get(0).startsWith("TITLE:")) {
            throw new IllegalArgumentException("Missing title line (expected TITLE: ...)");
        }
        if (lines.get(0).substring("TITLE:".length()).trim().isEmpty()) {
            throw new IllegalArgumentException("Level title must not be empty");
        }
        if (lines.size() == 1) {
            throw new IllegalArgumentException("Level grid must not be empty");
        }

        int width = -1;
        int playerCount = 0;
        int boxCount = 0;
        int goalCount = 0;

        for (int i = 1; i < lines.size(); i++) {
            String row = lines.get(i);
            if (width == -1) {
                width = row.length();
            }
            if (row.length() == 0) {
                throw new IllegalArgumentException("Level grid row at line " + (i + 1) + " is empty");
            }
            if (row.length() != width) {
                throw new IllegalArgumentException("Unequal row lengths at line " + (i + 1));
            }

            for (int col = 0; col < row.length(); col++) {
                char c = row.charAt(col);
                switch (c) {
                    case '#':
                    case ' ':
                    case ':':
                    case '^':
                        break;
                    case '.':
                        goalCount++;
                        break;
                    case '$':
                    case 'G':
                        boxCount++;
                        break;
                    case 'S':
                        break;
                    case '*':
                    case 'g':
                        boxCount++;
                        goalCount++;
                        break;
                    case '@':
                        playerCount++;
                        break;
                    case '+':
                        playerCount++;
                        goalCount++;
                        break;
                    default:
                        throw new IllegalArgumentException(
                                "Invalid character '" + c + "' at line " + (i + 1) + ", column " + (col + 1));
                }
            }
        }

        if (playerCount != 1) {
            throw new IllegalArgumentException(
                    playerCount == 0 ? "Level must contain exactly one player" :
                            "Level must contain exactly one player (found " + playerCount + ")");
        }
        if (boxCount == 0) {
            throw new IllegalArgumentException("Level must contain at least one box");
        }
        if (boxCount < goalCount) {
            throw new IllegalArgumentException(
                    "Number of boxes (" + boxCount + ") must be at least the number of goals ("
                            + goalCount + ")");
        }
    }
}
