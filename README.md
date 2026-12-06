# Mobile Tech Classroom — Collaborative Board Game

A local multiplayer educational board game built in Java Swing, exploring collaboration, resource allocation and the digital divide through a shared community project.

## Overview

The game is based on a scenario in which players collaborate to establish a mobile technology classroom in Makers Valley, Johannesburg. Rather than competing for individual victory, players work together towards a common objective while managing limited resources.

Built as a university group software engineering project, the application combines desktop GUI development, object-oriented modelling, game-state management and unit testing.

## Technology stack

- Java 17
- Swing and AWT
- JUnit Jupiter (JUnit 5)
- Maven (portable build and test configuration)
- UML modelling during the original development
- IntelliJ IDEA during original development

## Features

- Local two- to four-player game with player-name validation and setup screens.
- Graphical board, dice-based movement and turn progression.
- Resource squares and task squares.
- Objective and task ownership, multi-step task completion and resource dedication.
- Contributions of money and time to help other players progress.
- Task offers and collaborative decision-making.
- Information screen for tracking objectives and progress.
- End-game summary reporting resource contributions and completion status.
- Narrative epilogue connecting the game to the educational scenario.

## Gameplay

1. Select the number of players and enter player names.
2. Read the game rules and start the shared game.
3. Roll the dice, move around the board and claim or interact with tasks.
4. Collect, allocate or contribute resources to complete the required steps.
5. Complete all objectives collectively while avoiding resource depletion.

## Design

```mermaid
classDiagram
    Frame --> Game
    Game --> Board
    Board --> Player
    Board --> Square
    Square <|-- ResourceSquare
    Square <|-- TaskSquare
    TaskSquare --> Task
    Player --> Task
    Objective "1" o-- "*" Task
    Task "1" o-- "*" Step
    Step --> ResourceType
```

The class overview is simplified to highlight key relationships.

| Component | Responsibility |
| --- | --- |
| Main, Frame | Launches the application and controls screen navigation |
| Game, Board | Controls the game flow, board rendering and turn mechanics |
| Player | Tracks player position, resources, tasks and contributions |
| Objective, Task, Step | Models the objective hierarchy and resource-based progress |
| Square, ResourceSquare, TaskSquare | Represents board locations and their behaviours |
| NameInputScreen, PlayerAmountInputScreen | Handles player setup and validation |
| InfoScreen, TaskPopupDialog | Presents game information and task interactions |
| GameSummaryScreen, EpilogueScreen | Displays end-game results and narrative context |

## Project structure

```text
Mobile-Tech-Classroom-Board-Game/
├── src/               # Java classes and graphical assets
│   ├── Main.java
│   ├── Frame.java
│   ├── Game.java
│   ├── Board.java
│   └── ...
├── test/              # JUnit unit tests
├── pom.xml            # Maven configuration
├── .gitignore
└── README.md
```

The portfolio copy retains the game source and original tests. Internal coursework reports, meeting minutes, assessment briefs, design documents and machine-specific IDE configuration are excluded. The seven graphical assets are simple original demo replacements; the game logic is unchanged.

## Getting started

Install JDK 17 and use a desktop environment with graphical support.

From the repository root in Git Bash or a Bash-compatible terminal:

```bash
mkdir -p out
javac -d out src/*.java
java -cp out Main
```

Launch from the repository root: the implementation loads its graphical resources from the `src/` directory relative to the working directory. Keep the included demo assets alongside the Java source.

With Maven installed, an alternative is `mvn compile` followed by `java -cp target/classes Main` from the repository root.

Alternatively, open the repository in IntelliJ IDEA, configure JDK 17, mark `src/` as Sources and `test/` as Test Sources, then run Main.

## Testing

The test directory contains nine JUnit test classes covering:

- Player setup and movement, task claiming and resource contributions.
- Objectives, task ownership and task completion.
- Board square geometry and resource/task square state.
- Step completion and resource cost formatting.
- Valid, invalid and duplicate player names.

Run the tests with Maven from the repository root:

```bash
mvn test
```

Alternatively, import the Maven project into IntelliJ IDEA and run the tests there. The supplied tests demonstrate intended domain behaviour; a fresh JUnit test run and graphical play-through have not been verified in the portfolio preparation environment.

## Software engineering practices

The original group project included requirements analysis, use cases, class and sequence diagrams, and iterative development. Its code models the game domain through dedicated classes, uses inheritance for board-square specialisation and separates the main screens from game-state classes.

## Future improvements

- Introduce automated CI to build and run the Maven test suite.
- Separate game logic more fully from Swing rendering.
- Expand integration tests for full-turn and end-game scenarios.
- Improve accessibility and introduce configurable game scenarios.

**Project context:** Collaborative university group project. This repository presents the team's implementation; it does not imply sole authorship. Individual contributions can be documented separately where verified. Publish only with permission from the team and university, and include only authorised assets.
