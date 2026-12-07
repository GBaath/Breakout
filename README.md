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
We wanted to work on a game with a graphics user interface, and decided to recreate the classic Atari arcade game Breakout.
</p>

## Features

* Classic Breakout Gameplay
* Ball and Paddle physics
* Destructible Blocks
* Score keeping and high score persistance
* Win and Lose conditions

## Installation

### Using provided install script

#### Windows
* Download and execute the install.bat file
* Run play.bat from the Breakout directory to launch the game

#### MacOS & Linux
* Download the install.sh script.
* Add execute privileges to the script using "chmod +x install.sh"
* Run ./install.sh
* Run ./play.sh from the Breakout directory to launch the game.

### Building with Maven

* Clone the repo to your local machine
* Navigate to Breakout directory
* mvn test      - run tests
* mvn compile   - compile the cource code
* mvn package   - run tests, build and package the game into a JAR
* mvn javadoc   - generate Java documentation
* mvn exec:java - run the game

## How to Play
* Use either WASD or the Arrow Keys to navigte the menu and move the Paddle
* Use Enter or Space to confirm menu selections
* Destroy all blocks to complete the round and increase game difficulty (faster Ball, less wide Paddle)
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

