# Evernight
Created by Troy Cole

## Project Description
Welcome to Evernight. The premise of this game takes place in a forest. You play as a traveler who left their home in search of answers within a dark forest.
Your objective is to gather the keys, and optionally the notes, and proceed through the gates that open whenever the level's key is collected. But beware! You aren't alone... There are other "travelers" and uninvited guests with you.

## Controls
WASD / Arrow Keys - Movement
E - Interact with a sign
R - Reset all levels. The player remains in the current level.
Escape - Back to Main Menu

### Debug Controls
Hold "N" + "L" - Skip current level .
Hold "N" + "," - Go to previous level.
Hold "N" + "M" - Collect first 3 notes.
Hold "N" + "K" - Collect all notes & every ending. In other words, 100% completion of the game.
Hold "N" + "J" - Lose all progress in the game.
Press "T" - Teleport to cursor position.

## Requirements
A computer or laptop
 Java JDK (only tested for 25.0.5.1)

## Compiling, Running, & Testing
### (Without JUnit)
1. Run `javac (Get-ChildItem *.java | Where-Object { $_.Name -ne "GameTest.java" } | Select-Object -ExpandProperty Name)` to compile.
2. Run `java Main` to play.

### (With JUnit)
1. Run `javac -cp junit-platform-console-standalone-1.14.3.jar *.java` to compile.
2. Run `java Main.java` to play.
3. Run `java -jar junit-platform-console-standalone-1.14.3.jar execute -cp . --scan-class-path` to run tests.

# Assets
Every sprite within Evernight has been created by me through the use of Piskel, Paint 3D, and Pinetools.
The sprites fire, fireAnimated, gate, gate2, gate3, lantern, lostL, lostR, note, sign1, sign2, tree, wanderL, wanderR, wolfL, wolfL2, wolfR, wolfR2, key, and star have been created through Piskel. The cabin sprite was created through both Piskel and Paint 3D. The rustedKey sprite was created through both Piskel and Pinetools.

# GitHub
The GitHub page for this game can be found at https://github.com/Korra-os/Evernight
