# Pet Game

## Description

Pet Game is a simple interactive game where players can adopt, feed, and play with their virtual pets. The goal is to keep your pet happy and healthy by taking care of its needs.

## Features

- Adopt different types of pets
- Feed and take care of your pet
- Track pet happiness and health
- Simple and fun gameplay

## Installation

1. Clone this repository:
   ```bash
   git clone https://gitlab.sci.uwo.ca/courses/2025/01/COMPSCI2212/group27.git
   ```
2. Navigate to the project directory:
   ```bash
   cd pet-game
   ```
3. Build the project using Maven:
   ```bash
   mvn clean install
   ```

## Running the game

To run the game, open the src>main>java>petgame>VirtualPetMainMenu.java file and run

## Libraries

The petgame uses the JavaFX, Junit, and JSON libraries for its functionality. JavaFX for the frontend GUI, Junit for testing purposes, and JSON to store and retreive save game data

## How to play

When met with the main menu for the first time, there will be no saved files, so a new game must be made

The user chooses betweeen the 3 sprite options and names their pet

Throughout gameplay, pet vitals decrease naturally over time, and the user must click on actions to ensure they stay at a safe level, while earning points for actions

When the user is done with a session, they can hit the pause button, and save thier game to a save file, so that they can come back to it when they feel like later

## Parental controls

The game has a built in parental control functionality 

Parents can enter the password "1234" to log into the controls, and check statistics, make limits on what time the game can be played, and revive a dead pet

