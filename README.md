## Overview

CS-151 Project 2 for Fall 2025 is a Game Hub using JavaFX where users can log in or create an account, allowing them to play Snake or Blackjack, with their top five scores saved for each user. It was made to practice concepts of JavaFX, handing files, real world game application and object-oriented programming.

## Getting Started

1. Clone the repository:

```
git clone https://github.com/<your-username>/<your-repo>.git
cd <your-repo>
```

2. Open the project in your preferred Java IDE:

* IntelliJ IDEA
* Visual Studio Code
* Eclipse

Make sure you have Java 17 or higher and JavaFX configured (if not bundled through Gradle).

3. Build and run using Gradle:

macOS/Linux:

```
./gradlew build
./gradlew run
```

Windows:

```
gradlew.bat build
gradlew.bat run
```

If running from an IDE, set the main class to:
main.App

## Folder Structure

The project contains the following directories:

* src/main/java/main: Main application entry point
* src/main/java/menu: Main Menu screen
* src/main/java/snake: Snake game implementation
* src/main/java/blackjack: Blackjack game implementation
* src/main/java/highscore: High score manager

Additional files:

* user_accounts.txt: Stores usernames and passwords
* high_scores.txt: Stores Snake and Blackjack scores

Compiled output is placed in the build or bin folder depending on your setup.

## Account and High Score System

User accounts use the file:
user_accounts.txt
Format:

```
username,password
```

High scores use the file:
high_scores.txt
Format:

```
username,snake1,snake2,snake3,snake4,snake5,bj1,bj2,bj3,bj4,bj5
```

HighScoreManager responsibilities:

* Read and write score files
* Insert new scores in the correct order
* Load scores for display
* Keep only the top N scores per game

GameType is used to distinguish:

* SNAKE
* BLACKJACK

## Main Menu

The Main Menu displays:

* Logged-in username
* Top 5 Snake scores for the user
* Top 5 Blackjack scores for the user

Provides buttons to:

* Play Snake
* Play Blackjack
* Return to Login

## Snake Game

Snake is implemented using:

* JavaFX Canvas for rendering
* AnimationTimer for updates
* Grid-based movement with food spawning logic

Controls:

* Arrow keys: Move
* ESC: Pause
* ENTER or SPACE: Restart

Final scores are saved using the HighScoreManager.

## Blackjack Game

Blackjack includes:

* One human player
* Two AI opponents
* One dealer

The game consists of betting, hitting, standing and strategy. Player bet their funds until they run out where a Game Over screen appears.

A save/load system allows encoding the full game state as a string that can be pasted back into the game to continue.

High scores are updated based if they beat their previous top five score.

## Extra Credit

The group did the following for Extra Credit:

* Add different music to both games. You will need to store the mp3 file instead of relying on internet connection. 
* JUnit tests. Have a mix of both simple tests (for individual chunks of logic) as well as more thorough ones (that test how multiple components interact together). 

## Contributions
Samuel: Login system (user accounts and validation), High score system and formats, Main Menu UI and toolbars(Log Out and go to Main Menu), JavaFx Initial Set Up, LogInTest and LogInValidator Tests 

Isaac: Blackjack UI, AI logic, saving data and loading data, Game Over board, implementing Gradle: JavaFX and JUnit

Brandon: Snake Game mechanics and Rendering, pausing mechanic, high score update mechanic, music and controls

## Video Presentation
The following link is the video about the project with details and a demo:
https://drive.google.com/file/d/1zlA8Pyzx81z-XxefRWF7qPqzsTHQrJ5l/view?usp=sharing

## Future Improvements

* Replace text files with JSON or a database for more security
* Add more games (Tetris, Minesweeper, etc)
* Improve UI design with animations
* Add difficulty settings
