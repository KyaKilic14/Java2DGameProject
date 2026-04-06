Project Name: Cat Wizard Mario
Student: Kya Kilic
ID: 250028254
Module: Programming in Java
Milestone: Milestone 1
Update: Milestone 2

CONTENTS:
1. Game Overview
2. Controls
3. Features
4. Structure of Game
5. AI Usage Declaration
6. Reflections
7. Known Limitations
8. Plans for Milestone 2

Game Overview:
This project is a 2D scrolling platformer built using the CityEngine
physics library.
The player controls a cat wizard character who must navigate platforms,
avoid spike bushes, collect coins, and reach a portal to complete the level.

Controls:
W / Up Arrow / Space -- Jump
A / Left Arrow -- Move Left
D / Right Arrow -- Move Right
Click and aim with mouse to shoot

Features:
- Background image and custom level
- Multiple StaticBodies (platforms, pipes, bushes and a portal
- DynamicBody player (cat) character
- Collision detection with state changes
- Health system with damage and respawn
- Score & Lives tracking and HUD display
- Level complete overlay
- Invisible world boundaries (StaticBodies)
- Projectile shooting system (orb-based attacks)
- Enemy AI (patrol and chase behaviour)
- Multi-level system (Level 1, Level 2, Level 3)
- Increasing difficulty scaling across levels
- Checkpoint system with automatic saving
- Save and load functionality
- Multiple UI overlays (menu, respawn, level complete, end screen)
- Sound effects (hit, death, teleport) with mute toggle
- Background tint changes per level for atmosphere

Structure Of Game:

- The game uses a World object to manage physics and simulation.
- Custom classes extend CityEngine classes (e.g., summonWizard extends DynamicBody).
- StaticBody is used for platforms, pipes, bushes, and world boundaries.
- CollisionListeners handle:
  - Coin collection and score updates
  - Bush damage and health reduction
  - Portal level completion
- The HUD is rendered using paintForeground in a custom UserView subclass.
- Game class manages level switching, overlays, and global systems
- Checkpoint system stores player progress and allows reload
- Projectile and collision system handles combat interactions
- Monster class handles enemy behaviour, health, and animations
- Overlay classes handle UI screens (menu, death, completion)

AI Usage Declaration:

AI assistance (ChatGPT) was used during development for:
- Conceptual explanations of CityEngine features
- Debugging support for specific issues (e.g., physics behaviour, sound delays)
- Helping fix bugs and improve certain systems when problems occurred
- Occasional example snippets for specific features (e.g., collision handling, projectiles)
- Code cleanup and reorganisation to improve readability and structure

Most of the game logic, design decisions, and implementation were written and developed independently, with AI used as a support tool rather than to generate the full project.

Reflections:

- Coins cause the player to slow down
- Character can double jump
- Projectile direction initially inconsistent and required refinement
- Sound system caused delays/freezing and needed optimisation
- Checkpoint system was complex to implement correctly

Known Limitations:

- Coins slow the player down when picked up
- No animation when walking
- Some systems (e.g., checkpoints and save/load) may not handle all edge cases perfectly
- Enemy behaviour could be expanded further (e.g., more variety)

Plans for Milestone 2:

- Shootings & Projectiles
- Portals
- Moving enemies
- More collectables

Completed in Milestone 2:
- Fully implemented projectile combat system
- Added enemy AI with patrol and chase behaviour
- Implemented multi-level progression
- Added checkpoint save system
- Implemented save/load functionality
- Added sound effects and mute system
- Created multiple UI overlays for game states
- Improved visual feedback with background tinting