Project Name: Cat Wizard Mario
Student: Kya Kilic
ID: 250028254
Module: Programming in Java
Milestone: Milestone 1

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

Features:
- Background image and custom level
- Multiple StaticBodies (platforms, pipes, bushes and a portal
- DynamicBody player (cat) character
- Collision detection with state changes
- Health system with damage and respawn
- Score & Lives tracking and HUD display
- Level complete overlay
- Invisible world boundaries (StaticBodies)

Structure Of Game:

- The game uses a World object to manage physics and simulation.
- Custom classes extend CityEngine classes (e.g., summonWizard extends DynamicBody).
- StaticBody is used for platforms, pipes, bushes, and world boundaries.
- CollisionListeners handle:
  - Coin collection and score updates
  - Bush damage and health reduction
  - Portal level completion
- The HUD is rendered using paintForeground in a custom UserView subclass.

AI Usage Declaration:

AI assistance (ChatGPT) was used during development for:
- Conceptual explanations of CityEngine features
- Debugging support and understanding physics behaviour
- Generating example code snippets for specific tasks (e.g., movement logic, collision handling)
- Design advice for structuring classes
- Reorganising and tidying up code

Reflections:

- Coins cause the player to slow down
- Character can double jump

Known Limitations:

- Coins slow the player down when picked up
- No animation when walking

Plans for Milestone 2:

- Shootings & Projectiles
- Portals
- Moving enemies
- More collectables