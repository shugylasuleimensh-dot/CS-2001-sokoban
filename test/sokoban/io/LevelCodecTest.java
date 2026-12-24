package sokoban.io;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

public class LevelCodecTest {
    public static void main(String[] args) throws Exception {
        Path directory = Files.createTempDirectory("sokoban-codec-test");
        try {
            Path levelFile = directory.resolve("level.txt");
            Files.write(levelFile, java.util.Arrays.asList(
                    "TITLE: Codec sample",
                    "####",
                    "#@.#",
                    "#*$#",
                    "####"), StandardCharsets.UTF_8);

            Level loaded = LevelCodec.load(levelFile);
            if (!"Codec sample".equals(loaded.getTitle())) {
                throw new AssertionError("Title was not preserved");
            }

            Path saved = directory.resolve("saved.txt");
            LevelCodec.save(loaded, saved);
            Level roundTrip = LevelCodec.load(saved);
            if (!loaded.getTitle().equals(roundTrip.getTitle())) {
                throw new AssertionError("Saved title changed");
            }
            if (!loaded.getState().getPlayerPosition().equals(roundTrip.getState().getPlayerPosition())) {
                throw new AssertionError("Saved player position changed");
            }
            if (!loaded.getState().getBoxPositions().equals(roundTrip.getState().getBoxPositions())) {
                throw new AssertionError("Saved box positions changed");
            }
            if (!loaded.getState().getGoalPositions().equals(roundTrip.getState().getGoalPositions())) {
                throw new AssertionError("Saved goal positions changed");
            }

            Path starPlus = directory.resolve("special.txt");
            Files.write(starPlus, java.util.Arrays.asList(
                    "TITLE: Special symbols",
                    "#####",
                    "#+*$#",
                    "#####"), StandardCharsets.UTF_8);
            Level special = LevelCodec.load(starPlus);
            Path specialSaved = directory.resolve("special-saved.txt");
            LevelCodec.save(special, specialSaved);
            String savedSpecial = String.join("\n", Files.readAllLines(specialSaved));
            if (!savedSpecial.contains("*") || !savedSpecial.contains("+")) {
                throw new AssertionError("* and + symbols were not preserved");
            }

            Path mechanicsFile = directory.resolve("mechanics.txt");
            Files.write(mechanicsFile, java.util.Arrays.asList(
                    "TITLE: Mechanics",
                    "#######",
                    "#@G:g.#",
                    "#######"), StandardCharsets.UTF_8);
            Level mechanics = LevelCodec.load(mechanicsFile);
            Path mechanicsSaved = directory.resolve("mechanics-saved.txt");
            LevelCodec.save(mechanics, mechanicsSaved);
            Level mechanicsRoundTrip = LevelCodec.load(mechanicsSaved);
            if (mechanicsRoundTrip.getState().getGravityBoxPositions().size() != 2) {
                throw new AssertionError("Gravity box types were not preserved");
            }
            if (!((sokoban.model.FloorCell) mechanicsRoundTrip.getState()
                    .getCellAt(new sokoban.model.Position(1, 3))).isPlayerOnly()) {
                throw new AssertionError("Player-only tile was not preserved");
            }

            Path purpleFile = directory.resolve("purple.txt");
            Files.write(purpleFile, java.util.Arrays.asList(
                    "TITLE: Purple gate",
                    "######",
                    "#@^$.#",
                    "######"), StandardCharsets.UTF_8);
            Level purple = LevelCodec.load(purpleFile);
            Path purpleSaved = directory.resolve("purple-saved.txt");
            LevelCodec.save(purple, purpleSaved);
            Level purpleRoundTrip = LevelCodec.load(purpleSaved);
            if (!((sokoban.model.FloorCell) purpleRoundTrip.getState()
                    .getCellAt(new sokoban.model.Position(1, 2))).isUpwardEntryOnly()) {
                throw new AssertionError("Purple gate was not preserved when saving");
            }

            Level levelOne = LevelCodec.load(Path.of("src", "sokoban", "levels", "level1.txt"));
            if (levelOne.getState().getGravityBoxPositions().size() != 1
                    || !levelOne.getState().getGravityBoxPositions()
                    .equals(levelOne.getState().getBoxPositions())) {
                throw new AssertionError("Level 1 must contain exactly one red gravity box");
            }

            Level levelTwo = LevelCodec.load(Path.of("src", "sokoban", "levels", "level2.txt"));
            if (levelTwo.getState().getRows() != 6 || levelTwo.getState().getCols() != 8) {
                throw new AssertionError("Level 2 must be 6 rows by 8 columns including its walls");
            }
            if (levelTwo.getState().getSupportBoxPositions().size() != 1
                    || levelTwo.getState().getGravityBoxPositions().size() != 1
                    || levelTwo.getState().getGoalPositions().size() != 1) {
                throw new AssertionError("Level 2 should contain one support box, one gravity box, and one goal");
            }
            if (!levelTwo.getState().getPlayerPosition().equals(new sokoban.model.Position(4, 2))
                    || !levelTwo.getState().getGravityBoxPositions()
                    .contains(new sokoban.model.Position(1, 2))
                    || !levelTwo.getState().getSupportBoxPositions()
                    .contains(new sokoban.model.Position(3, 5))
                    || !levelTwo.getState().getGoalPositions()
                    .contains(new sokoban.model.Position(1, 6))) {
                throw new AssertionError("Level 2 elements do not match the supplied map");
            }
            Path levelTwoSaved = directory.resolve("level-two-saved.txt");
            LevelCodec.save(levelTwo, levelTwoSaved);
            Level levelTwoRoundTrip = LevelCodec.load(levelTwoSaved);
            if (!levelTwoRoundTrip.getState().getSupportBoxPositions()
                    .equals(levelTwo.getState().getSupportBoxPositions())) {
                throw new AssertionError("Level 2 support box was not preserved when saving");
            }

            Level levelThree = LevelCodec.load(Path.of("src", "sokoban", "levels", "level3.txt"));
            if (levelThree.getState().getRows() != 7 || levelThree.getState().getCols() != 9) {
                throw new AssertionError("Level 3 should be 5x7 inside a one-cell wall border");
            }
            if (!levelThree.getState().getPlayerPosition().equals(new sokoban.model.Position(5, 2))
                    || !levelThree.getState().getGravityBoxPositions()
                    .contains(new sokoban.model.Position(4, 2))
                    || !levelThree.getState().getSupportBoxPositions()
                    .contains(new sokoban.model.Position(4, 5))
                    || !levelThree.getState().getGoalPositions()
                    .contains(new sokoban.model.Position(3, 7))) {
                throw new AssertionError("Level 3 pieces do not match the supplied map");
            }
            if (!((sokoban.model.FloorCell) levelThree.getState()
                    .getCellAt(new sokoban.model.Position(2, 2))).isUpwardEntryOnly()) {
                throw new AssertionError("Level 3 symbol 7 should be the purple gate");
            }

            Level levelFour = LevelCodec.load(Path.of("src", "sokoban", "levels", "level4.txt"));
            if (levelFour.getState().getRows() != 15 || levelFour.getState().getCols() != 16) {
                throw new AssertionError("Level 4 should have its 13x14 map inside a wall border");
            }
            if (!levelFour.getState().getPlayerPosition().equals(new sokoban.model.Position(1, 1))
                    || !levelFour.getState().getGravityBoxPositions()
                    .contains(new sokoban.model.Position(1, 3))
                    || levelFour.getState().getSupportBoxPositions().size() != 4
                    || levelFour.getState().getGoalPositions().size() != 1
                    || !levelFour.getState().getGoalPositions()
                    .contains(new sokoban.model.Position(13, 14))) {
                throw new AssertionError("Level 4 pieces do not match the supplied map");
            }
            for (sokoban.model.Position purplePosition : new sokoban.model.Position[] {
                    new sokoban.model.Position(4, 12), new sokoban.model.Position(7, 14)
            }) {
                if (!((sokoban.model.FloorCell) levelFour.getState().getCellAt(purplePosition))
                        .isUpwardEntryOnly()) {
                    throw new AssertionError("Level 4 should preserve both purple tiles");
                }
            }

            Level levelFive = LevelCodec.load(Path.of("src", "sokoban", "levels", "level5.txt"));
            if (levelFive.getState().getRows() != 7 || levelFive.getState().getCols() != 7) {
                throw new AssertionError("Level 5 should have its 5x5 map inside a wall border");
            }
            if (!levelFive.getState().getPlayerPosition().equals(new sokoban.model.Position(1, 1))
                    || !levelFive.getState().getGravityBoxPositions()
                    .contains(new sokoban.model.Position(1, 3))
                    || !levelFive.getState().getGoalPositions()
                    .contains(new sokoban.model.Position(5, 1))) {
                throw new AssertionError("Level 5 pieces do not match the supplied map");
            }
            for (sokoban.model.Position yellow : new sokoban.model.Position[] {
                    new sokoban.model.Position(2, 5),
                    new sokoban.model.Position(4, 1),
                    new sokoban.model.Position(4, 5)
            }) {
                if (!((sokoban.model.FloorCell) levelFive.getState().getCellAt(yellow))
                        .isPlayerOnly()) {
                    throw new AssertionError("Level 5 should preserve all yellow tiles");
                }
            }

            Level levelSix = LevelCodec.load(Path.of("src", "sokoban", "levels", "level6.txt"));
            if (levelSix.getState().getRows() != 11 || levelSix.getState().getCols() != 16) {
                throw new AssertionError("Level 6 should have its 9x14 map inside a wall border");
            }
            if (!levelSix.getState().getPlayerPosition().equals(new sokoban.model.Position(1, 1))
                    || !levelSix.getState().getGravityBoxPositions().equals(java.util.Set.of(
                    new sokoban.model.Position(1, 2), new sokoban.model.Position(1, 11)))
                    || !levelSix.getState().getSupportBoxPositions().equals(java.util.Set.of(
                    new sokoban.model.Position(2, 8), new sokoban.model.Position(4, 13)))
                    || !levelSix.getState().getGoalPositions()
                    .equals(java.util.Set.of(new sokoban.model.Position(9, 1)))) {
                throw new AssertionError("Level 6 pieces do not match the supplied map");
            }
            int yellowCount = 0;
            int purpleCount = 0;
            for (int row = 0; row < levelSix.getState().getRows(); row++) {
                for (int col = 0; col < levelSix.getState().getCols(); col++) {
                    sokoban.model.Cell cell = levelSix.getState()
                            .getCellAt(new sokoban.model.Position(row, col));
                    if (cell instanceof sokoban.model.FloorCell) {
                        sokoban.model.FloorCell floor = (sokoban.model.FloorCell) cell;
                        if (floor.isPlayerOnly()) {
                            yellowCount++;
                        }
                        if (floor.isUpwardEntryOnly()) {
                            purpleCount++;
                        }
                    }
                }
            }
            if (yellowCount != 7 || purpleCount != 1) {
                throw new AssertionError("Level 6 should preserve seven yellow tiles and one purple tile");
            }

            System.out.println("ALL LEVEL CODEC TESTS PASSED!");
        } finally {
            try (java.util.stream.Stream<Path> paths = Files.walk(directory)) {
                paths.sorted(Comparator.reverseOrder()).forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (Exception ignored) {
                    }
                });
            }
        }
    }
}
