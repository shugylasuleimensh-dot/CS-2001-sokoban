JAVA=javac
OUT=out
SRC=$(shell find src test -name '*.java')

.PHONY: all test run clean

all:
	mkdir -p $(OUT)
	$(JAVA) -d $(OUT) $(SRC)

test: all
	java -cp $(OUT) sokoban.logic.GameLogicSmokeTest
	java -cp $(OUT) sokoban.logic.GameMechanicsTest
	java -cp $(OUT) sokoban.logic.LevelProgressionTest
	java -cp $(OUT) sokoban.io.LevelValidatorTest
	java -cp $(OUT) sokoban.io.LevelCodecTest

run: all
	java -cp $(OUT) sokoban.gui.Main

clean:
	rm -rf $(OUT)
