# Breakout
<p>
A remake of the classic Atari game Breakout!
</p>

![Gameplay Screenshot](screenshots/breakout.png)

## About the Project
<p>
Group assignment for the Development Tools course at the Java Enterprise Developer program at YRGO. Autumn 2026.
</p>
<p>
We decided to work on a game with a graphics user interface, and decided to recreate the classic Atari arcade game Breakout.
</p>

## Features

* Classic Breakout Gameplay
* Ball and Paddle physics
* Destructible Blocks
* Score keeping and persistance
* Win and Lose conditions

## Installation

### Using provided install script

* Clone the repo to your local machine
* Run install.sh to test, build and package the game.
* Run play.sh to run the game.

### Building with Maven

* mvn test| Run tests
* mvn compile | Compile the cource code
* mvn package | Run tests, build and package the game into a JAR
* mvn javadoc | Generate Java documentation
* mvn exec:java | Run the game

## How to Play
* Use either WASD or the Arrow Keys to navigte the menu and move the Paddle
* Use Enter or Space to confirm menu selections
* Destroy all blocks to complete the level
* If the ball reaches the bottom end of the window, the game is over

## Technologies and Tools
* Maven
* Java
* JUnit 6
* Java.awt graphical user interface

## Contributors
* Gustav Bååth
* Stefan Markan
* David Lindh

