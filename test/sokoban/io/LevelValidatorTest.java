package sokoban.io;

import java.util.Arrays;
import java.util.List;

public class LevelValidatorTest {
    public static void main(String[] args) {
        expectValid(Arrays.asList("TITLE: Valid", "#####", "#@$.#", "#####"));
        expectValid(Arrays.asList("TITLE: Surplus boxes", "#######",
                "#@GG..#", "#######"));
        expectInvalid(List.of(), "empty file");
        expectInvalid(Arrays.asList("#####", "#@$.#", "#####"), "missing title");
        expectInvalid(Arrays.asList("TITLE: Bad", "###", "#@$#", "#####"), "unequal rows");
        expectInvalid(Arrays.asList("TITLE: Bad", "#####", "#@x.#", "#####"), "invalid character");
        expectInvalid(Arrays.asList("TITLE: Bad", "#####", "#@@.#", "#####"), "two players");
        expectInvalid(Arrays.asList("TITLE: Bad", "#####", "#@..#", "#####"), "zero boxes");
        expectInvalid(Arrays.asList("TITLE: Bad", "#####", "#@$ .#", "#####"), "unequal boxes and goals");
        System.out.println("ALL LEVEL VALIDATOR TESTS PASSED!");
    }

    private static void expectValid(List<String> lines) {
        LevelValidator.validate(lines);
    }

    private static void expectInvalid(List<String> lines, String caseName) {
        try {
            LevelValidator.validate(lines);
            throw new AssertionError("Expected validation failure: " + caseName);
        } catch (IllegalArgumentException expected) {
        }
    }
}
