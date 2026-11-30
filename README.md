# Project Name

Game Backlog Selector

## The Problem

It can be really difficult to figure out which video game you want to play, especially when you have a large, expansive backlog of games that you want to play. Sometimes, it can even take more time to decide which game to play than it takes to actually play it, and sometimes you get so fatigued from deciding which game to play that you don't end up playing anything at all.

## How It Works

An app where you can put in all the games on your backlog, and it will randomly choose a game for you to play from that list, potentially with filters if you have a specific preference for genre

![System diagram](docs/Flowchart.png)

## Tech Stack

 - **Language**: Java
 - **Libraries**:
    - Java Swing to create the UI
    - GSON for saving/loading
 - Local JSON file used for storing the backlog

## Roadmap

 - [x] Set up Git repository/Java project
 - [x] Build a basic Swing interface including an input text field, an 'Add' button, and a button to select a game (not programmed yet)
 - [x] Implement adding games to an internal list using the text field
 - [x] Show the games currently in the list and allow for removal from the list
 - [x] Program the random game button to actually select a random game from the list
 - [x] Add local saving of the game list to a JSON file
 - [x] If enough time is left, create categorization system of games
 - [ ] If enough time is left, connect to steam API to grab cover images of entered games
 - [ ] Display the cover image of games next to their title
 - [ ] If enough time is left, connect to steam API to grab genres of games
 - [ ] Allow for filtering the list by genre

## How to Run

If you have not cloned the repo yet, run these lines:

git clone https://github.com/Slooper425/Game-Backlog-Selector

cd BacklogRoulette

Once you've cloned the repo and entered the file, run these lines:

---

**Windows:**

mkdir bin

javac -cp "lib/\*" -d bin src/*.java

java -cp "bin;lib/*" Main

---

**macOS / Linux:**

mkdir bin

javac -cp "lib/\*" -d bin src/*.java

java -cp "bin:lib/*" Main

---

Once the project is running, input your games, such as "Hades", "Hollow Knight", "Risk of Rain 2", or whatever you want. Then, press Select Random Game to get a random game from your list.

## Demo

[https://www.youtube.com/watch?v=mUIAKrmSe_Q](url)

## Author

Sahil Tallapaneni
