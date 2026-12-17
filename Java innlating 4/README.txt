

## Requirements

- Java JDK 17
- JavaFX SDK 17
- Visual Studio Code with the Java Extension Pack

The Java and JavaFX paths in `.vscode/settings.json` and `.vscode/launch.json` may need to be adjusted depending on your installation.

## Running the game

Open the `Java innlating 4` folder in VS Code.

Run `Main.java` or use the `Bombastic Player1` launch configuration.

Select Start Game from the main menu.

## Controls

Player 1:
- W, A, S, D – Movement
- Space – Place bomb

Player 2:
- Arrow keys – Movement
- Enter – Place bomb

Both players play locally using the same keyboard.

## Running the chat

1. Run `ServerApp.java` to start the chat server on port 8888.
2. Run `Main.java` twice to open two clients.
3. Open Chat in both clients.
4. Connect both using localhost and port 8888 with different usernames.

Alternatively, use the following VS Code launch configurations:

- Bombastic Chat Server (8888)
- Bombastic Player1
- Bombastic Player2

The server is only required for the chat functionality, not for playing the game.

## Project structure

- bombastic/ – Application, game logic, menus, animations and chat client.
- server/ – Chat server.
- assets/ – Game sprites and animations.
- resources/ – Menu backgrounds.
- .vscode/ – Development and launch configurations.