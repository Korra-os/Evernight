# Evernight Reflection
This reflection discusses each level map implementation from entry 3.

## 1. Level 1 Map Creation
Initially, all three levels only had walls around the edges, one wolf enemy, and one wanderer enemy. I instructed the agent to “generate a map for the first level” with randomly placed walls and the general positions of the player and enemies. I specified there should be no wolves in level 1 and that levels 2 and 3 were to be unchanged.

The agent implemented the first level, but its layout was randomized each time the game was started. I did not want this as it could cause potential issues with player and enemy movement, as well as later features such as light maps for each level.

I then thought about how each level could be hardcoded with a defined layout, and I thought about using a text file to do this. I adjusted the prompt and told the agent to “...create a file called ‘Level1.txt’ that contains an 18-row, 24-column map…” I provided the agent with a key explaining what each symbol represented, such as having ‘#’ for walls, ‘_’ for empty spaces, ‘A’ for wanderers, and so on. I told it to “not do anything else” beyond creating this text file.

Despite this clarification, the agent struggled to generate the map as it repeatedly failed to make 18 rows with 24 columns per row. This resulted in the agent timing out several times and never creating the text file correctly.

After more thought, I created my own layout using Paint 3D, with each color representing a different type of block or enemy. I then converted that layout into a symbol-based key and told the agent to create the first level layout using that key. Once again, I insisted that the level map was to be a “hardcoded level layout” and that it “[could] not be changed” unless the file were edited directly. As a result, the agent successfully created a hardcoded level layout for level 1.

## 2. Levels 2 & 3
For level 2, I instructed the agent to use level 1 as a base, but it instead created a randomly generated layout. I then designed my own layout using the same symbol key, adding a “W” for the wolf enemy, and told the agent to create level 2 based on this layout, ensuring it was hardcoded. After some time, it successfully created level 2.

I repeated the same process for level 3; however, the agent struggled to ensure every row had 24 columns, resulting in a time-out. After clarifying that my layout was correct, the agent eventually succeeded in creating level 3.

## 3. Testing
Throughout the process, I reviewed the agent’s proposed changes and copied the code into a second Java editor to run the game and see what had changed.

## 4. What I Would Change
Looking back, I would make my prompts more specific and consider any potential issues. For example, I could have accounted for the layouts being randomized and told the agent to make them hardcoded and unchanging. I could also have split the prompts up into smaller steps, such as creating a file for each level first, defining the layout, and then implementing it into the game.