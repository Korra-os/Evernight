Troy Cole  
The added feature I chose to implement is a dynamic lighting and a sanity meter system. The player must stay in the light in order to maintain their sanity; going out into the dark will result in their sanity being lowered, while returning into the light refills the meter. This feature is the right size as it adds a key gameplay element which impacts how the game is played entirely and also requires the implementation of two interconnected systems to create this key element.

Decomposition Table:
| \# | Step | Oracle |
| :---: | :---- | :---- |
| 1 | Evernight foundation: game window, menu, game screens, and basic player render | eyes / run |
| 2 | Player movement and WASD/arrow-key movement | eyes / run |
| 3 | Collisions (walls, obstacles) | test / run |
| 4 | Enemy 1: Patrolling wanderer \+ lose condition | eyes / run |
| 5 | Enemy 2: Chasing wolves \+ lose condition | eyes / run |
| 6 | Creation of level 1, level 2, and level 3 | eyes / run |
| 7 | Implement win condition and level progression | test / run |
| 8  | Add gateway transitions to walk between levels                                              | test / run           |
| 9  | Replace placeholders with player, enemy, and ambient sprites                                                             | eyes / run           |
| 10 | Add animations for players and enemies | eyes |
| 11 | Twist, part 1: Light mapping per level, including fire and lantern blocks    | eyes / run |
| 12 | Twist, part 2: Sanity meter: sanity loss and recovery | test / run |
| 13 | 10+ JUnit tests for game logic and twist feature | test |

Tour
| Requirement | Where to see it |
| :---- | :---- |
| Two different opponents | Wanderers will patrol stage 1 and wolves will chase starting from stage 2 and onwards. |
| Three kinds of things in the world  | Walls block you, notes are collectibles within levels, keys open the exit. Progress through each level by collecting keys and entering the level's gateway. |
| Three stages  | Levels 1-3. Hold "N" + "L" to skip a level. Press "T" to go to cursor position. |
| Animation  | Player, wanderers, and wolf movement, as well as fires in each level. |
| Twist  | Visible from stage 1 and onwards. with increasing intensity. |

Entry \#1 – Convert the existing code from my Rainbeat project into a foundation for Evernight.  
**Prompts: (3)**  
I asked the agent to rewrite code for Game.java, Inputs.java, and Display.java to replace the Rainbeat project code. I told it that Game.java is to manage the game window and screen states, Inputs.java is to use WASD and arrow keys for movement, and that Display.java is to display a grid pattern with a temporary player placeholder.  
**Result:**  
Prompt 1 – ACCEPTED: Replaced the Rainbeat Game.java to implement Evernight’s menu, gameplay, game-over, and win states. The agent added an unexpected moveCooldown method, but I kept it to implement later on. 
Prompt 2 – REJECTED the first diff: the agent used the ternary operator, which I forgot about. After researching, I ACCEPTED this diff. The agent changed Rainbeat’s controls to WASD and arrow-key movement.  
Prompt 3 – REJECTED the first diff; the agent got too confused. After  adjusting the prompt, I ACCEPTED the second diff: Replaced Rainbeat’s interface with Evernight’s menu, gameplay grid, and end screens.   
**Verified by:**
* Ran `Main.java` and verified each screen displayed correctly  
* Tested WASD and arrow-key movement, but the player did not move.

**Went wrong:**
* Knowledge gap: The agent had used the ternary operator in Inputs.java. After reviewing lectures and researching, I remembered and understood how the syntax worked.  
* Movement error: Initially, the player wouldn’t move. After requesting for the agent to resolve the problem and connecting the inputs across the files, I had retested and confirmed that the movement now worked.  
* Compilation errors: The agent struggled with editing one file at a time as a result of pre-existing code from Rainbeat. I clarified that these files would be changed later on.  
* Prompt typo: I had a typo in my third prompt which confused the agent about what file to edit. After editing the prompt and clarifying the correct file to edit, this issue was resolved.

Entry \#2 - Creation of walls and enemies. 
**Prompts: (3)**  
I had told the agent to create a wall system based off of a grid pattern to block players and enemies from passing through. Then, I told it to create two enemies, a "wanderer" who patrols left and right and a "wolf" who chases the player within its line of sight.    
**Result:**  
Prompt 1: ACCEPTED - Brown wall tiles and the grid system were successfully implemented without complications.
Prompt 2: REJECTED the first diff: the wanderer initially stopped at a wall. After changing the prompt, I ACCEPTED the second diff: the agent implemented a wanderer who moves right, turns once a wall is hit, and repeats this behavior.
Prompt 3: REJECTED the first diff: the wolf did not move diagonally. After explaining this to the agent in the prompt, I ACCEPTED the second diff: the agent added a wolf that chased the player once it was near the wolf. 
**Verified by:**
* Ran `Main.java` and verified that the walls stopped both players and enemies
* Ran `Main.java` and ensured both enemies worked as intented: the player went to a GAME_OVER screen if hit.

**Went wrong:**
* Wanderer stopped: Once it hit a wall, it would stop rather than turn around. I clarified that this is not how the movement behavior should be and the agent fixed this issue.
* The wolf didn't move diagonally: The wolf only chased and moved left, up, right, and down, one square at a time. After telling the agent that it should move diagonally, it resolved this problem.
* Wolf and player speeds too fast: I slowed down both of the speeds, with the player being slightly faster.

Entry \#3 - Creation of levels 1, 2, and 3. 
**Prompts (3):**  
I instructed the agent to first generate one level. After figuring out and implementing the first level completely, I told the agent to create the same for the other two levels.  
**Result:**  
Prompt 1: REJECTED the first diff: the agent created a randomized level when I wanted it to be static. After adjusting the prompt, I REJECTED the second diff: the level remained randomized. After prompting again, I told the agent to create a fixed level using a hardcoded layout I had created for the level. After several iterations, I ACCEPTED: it created a layout for the first level using the layout I created.
Prompt 2: REJECTED the first diff: the agent got confused by the prompt and made the level randomized. After several iterations and creating my own layout for level 2, I ACCEPTED a later diff: the agent created a layout for the second level using the layout I had created.
Prompt 3: REJECTED the first diff: the agent got confused by the number of lines in the prompt. After several iterations, I ACCEPTED: the agent created a layout for the third level.
**Verified by:**
* Ran `Main.java` and ensured the layout matched the coded key for each level.

**Went wrong:**
* The agent struggled to create a level system from a plain text file as initially told. I later told it to create this using a separate level file, for each level, and it succeeded in doing so.
* The agent consistently struggled to count the correct number of rows it generated. I manually copied the layout and instructed the agent that the layout format is correct, and it adjusted the rest of the code to fit for each level.

Entry \#4 - Implement a portal-based level system, rather than timed, and enable the traveling across levels.
**Prompts: (4)**  
I commanded the agent to first create a new block that the player could step on to take them to the next level. After this, I told the agent to implement a key system where a player must collect a key before being able to enter the next level. Finally, I instructed the agent to add the ability to traverse across levels while making each win portal separate arrays and adding an invisible "X" tile that acted as a "back" gateway to the previous level.
**Result:**  
Prompts 1 & 2: ACCEPTED the first diff: the agent correctly created both a gateway that the player could step on in order to proceed to the next level and added a key that needed to be touched by the player in order for the gateway to be unlocked.
Prompt 3: REJECTED the first diff: the agent successfully created the array but did not properly send the player to the correct tile and/or level. After a couple iterations, I ACCEPTED the agent's requests: the "X" tiles were successfully implemented which allowed for players to travel across previous and current levels at their own will.
**Verified by:**
* Ran `Game.java` and first tested the portal alone, with its functionality working correctly.
* Ran `Game.java` again and tested the key feature, with the gateway unlocking after the key was collected.
* Ran `Game.java` and tried walking through both the gateways to the next level and the "X" tiles.

**Went wrong:**
* When initially stepping on an "X" tile, it would send you either the wrong level or the wrong tile. After adjusting the prompt and getting the agent to fix the "X" tile, it still struggled to send the player to the correct square, so I manually edited the code to get the array for the "X" tiles and the previous level gateways to line up correctly.

Entry \#5 - Replacing placeholders with sprites for each character and adding animations. 
**Prompts: (13)**  
After creating png files for each object and character in the game, I first told the agent through several prompts to replace the wall, the first two level gateways, level 3's end gateway and a secret level 1 end gateway, notes, lantern, and both keys placeholder appearances with the sprites I created in a sprites folder. Afterwards, I created animations for the fires, player, wanderer, and wolf characters and instructed the agent to implement their animations into the game.
**Result:**  
Prompts 1 through 8: ACCEPTED the first diff: the agent successfully replaced the static sprites with no issues.
Prompt 9: REJECTED the first diff: the agent got confused with the sprite sheet. After clarifying dimensions, I ACCEPTED the diff: the agent correctly animated the fire texture.
Prompt 10: REJECTED the first diff: the agent struggled with animating the wolf due to the diagonals. After clarifying the diagonals shouldn't impact the sprite, I ACCEPTED the diff: it used the wolf sprites rather than a placeholder dot.
Prompts 11 & 12: ACCEPTED the first diff: the agent took a period of time to think, but it successfully animated the player and the wanderer textures.
**Verified by:**
* Ran `Main.java` and visibly saw each texture as it should behave.

**Went wrong:**
* The fire animation was through a sprite sheet which the agent struggled to understand. After clarifying the 32x32 dimensions for each sprite, the agent was able to successfully animate the fire.
* The agent got confused upon how the level 1 and 2 wolf's diagonal movement, and chasing movement, were meant to work with a sprite and it timed out when thinking. After clarifying the prompt, it was able to correctly animate the wolf when it walks diagonally and when it is chasing the player.

Entry \#6 - Addition of each level's light map, the player's sanity feature, and a health bar.   
**Prompts: (5)**  
I requested for the agent to create a light map for  level 1, level 2, and level 3. Afterwards, I requested that the agent add a sanity meter to the player with the level rising or decreasing depending upon the light level from a level's light map. Finally, I told the agent to implement a health bar with three lives and a 2-second invulnerability frame between hits.
**Result:**  
Prompt 1: REJECTED the first diff: the agent timed itself out thinking about how to implement the light map into the game. After creating my own light map, based off of the level map layout, I edited the prompt and ACCEPTED the next diff: the agent was successfully able to create a light map for level 1
Prompts 2 & 3: ACCEPTED the first diff: after copying the level 1 light map over to the level 2 and level 3 light map files, the agent understood the task and was able to implement the same base light map for levels 2 and 3, as well as connect the given sprites to each light level that the levels contain based off of the individual light maps.
Prompt 4: ACCEPTED the first diff: the agent successfully implemented a sanity feature for the player. I later on edited the values and adjusted some settings to make the game more fair in the later stages.
Prompt 5: ACCEPTED the first diff: the agent struggled to figure out how to make invincibility frames, but after some clarification throughout the process, it was able to successfully implement a health system.
**Verified by:**
* Ran `Main.java` after implementing the sanity feature and visibly saw the light levels, as well as visually seeing the sanity bar increase and decrease depending upon the light level in the tile.
* Ran `Main.java` and intentionally lost sanity and got hit by enemies under several scenarios to test the health system.

**Went wrong:**
* The agent struggled with figuring out how to create a light map for each level. After making a separate light map file and explaining different light map levels, 0 through 5, and their functionality; the agent was able to successfully create a light map for level 1 and use it as a base to use for the following levels.
* The agent struggled implementing the health system due to numerous possibilities of damage that could be sustained, of which would originally end the game. However, it was able to think through these complications and carry out with making a successful health system for the player.

**Sprite Usage**
Every sprite within Evernight has been created by me through the use of Piskel, Paint 3D, and Pinetools.
The sprites fire, fireAnimated, gate, gate2, gate3, lantern, lostL, lostR, note, sign1, sign2, tree, wanderL, wanderR, wolfL, wolfL2, wolfR, wolfR2, key, and star have been created through Piskel. The cabin sprite was created through both Piskel and Paint 3D. The rustedKey sprite was created through both Piskel and Pinetools.