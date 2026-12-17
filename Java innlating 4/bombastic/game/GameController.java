
package bombastic.game;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;

public class GameController {

    private final GameModel gameModel;
    private final GameView gameView;

    private boolean player1BombPressed = false;
    private boolean player2BombPressed = false;

    public GameController(GameModel gameModel, GameView gameView) {
        this.gameModel = gameModel;
        this.gameView = gameView;
    }

    public void initializeKeyBindings(Scene scene) {

        scene.setOnKeyPressed(event -> {
            event.consume();
            handleKey(event.getCode(), true);
        });

        scene.setOnKeyReleased(event -> {
            event.consume();
            handleKey(event.getCode(), false);
        });

        gameView.setFocusTraversable(true);
        gameView.requestFocus();
    }

    private void handleKey(KeyCode key, boolean pressed) {
        switch (key) {
            case W:
                gameModel.getPlayer1().setMovingUp(pressed);
                break;
            case S:
                gameModel.getPlayer1().setMovingDown(pressed);
                break;
            case A:
                gameModel.getPlayer1().setMovingLeft(pressed);
                break;
            case D:
                gameModel.getPlayer1().setMovingRight(pressed);
                break;
            case UP:
                gameModel.getPlayer2().setMovingUp(pressed);
                break;
            case DOWN:
                gameModel.getPlayer2().setMovingDown(pressed);
                break;
            case LEFT:
                gameModel.getPlayer2().setMovingLeft(pressed);
                break;
            case RIGHT:
                gameModel.getPlayer2().setMovingRight(pressed);
                break;

            // Holding a bomb key should only place one bomb.
            case SPACE:
                if (pressed && !player1BombPressed) {
                    gameModel.placeBomb(gameModel.getPlayer1());
                }
                player1BombPressed = pressed;
                break;
            case ENTER:
                if (pressed && !player2BombPressed) {
                    gameModel.placeBomb(gameModel.getPlayer2());
                }
                player2BombPressed = pressed;
                break;
        }
    }
}
