# CS-2001 Sokoban

## Run

Open the project root in IntelliJ IDEA, set the project JDK to 17 or newer,
then run `src/sokoban/gui/Main.java`. Select the available level from the
**Levels** menu.
Arrow keys or WASD move; the controls and **Game** menu include undo and
deadlock highlighting.

Run the test suite from the project root with `make test`.

## Level symbols

Level files are in `src/sokoban/levels`. `#` is a wall, space is floor, `.`
is a goal, `$` is a regular box, `*` is a regular box on a goal, `@` is the
player, and `+` is the player on a goal. `G` is a gravity box; it can be
pushed, then falls until the space below is blocked by a wall, box, player,
or player-only tile. `g` is a gravity box on a goal. `S` is a static support
box that does not count toward the win condition. `:` is a yellow tile that
players can cross but boxes cannot enter. `^` is a purple gate: players can
enter only by moving up into it from below, then leave in any direction.
Regular boxes can enter purple. Gravity boxes can be pushed through it, but
when falling from above they stop on top of it instead of falling through.
Pushing a row of boxes moves the whole chain, including G boxes; gravity is
applied after the push.

Level 1 has one red G box and takes five pushes to reach the goal. Level 2's
gravity box must reach the goal; its static support box does not count toward
winning. Level 3 uses a purple gate and the supplied maze layout. Level 4's
four static boxes are support boxes; only its G box must reach the goal. Level
5 uses the yellow player-only tiles. Level 6 has two G boxes and one goal;
either gravity box can be placed on the goal to win.
