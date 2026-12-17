
package bombastic.game;

import java.util.concurrent.ExecutionException;
import java.util.function.Supplier;

import javafx.animation.AnimationTimer;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class Game extends VBox {

    private final Button mainMenuButton;
    private final Button playAgainButton;

    private GameModel gameModel;
    private final GameView gameView;
    private GameController gameController;

    private final Supplier<String> arenaProvider;

    private final AnimationTimer gameLoop;
    private long lastTime = 0;

    public Game(Supplier<String> arenaProvider) {

        this.arenaProvider = arenaProvider;

        gameView = new GameView();

        mainMenuButton = new Button("Main Menu");
        playAgainButton = new Button("Play Again");

        playAgainButton.setVisible(false);
        playAgainButton.setManaged(false);

        HBox buttonBar = new HBox(10);
        buttonBar.setAlignment(Pos.CENTER);
        buttonBar.getChildren().addAll(
                mainMenuButton,
                playAgainButton
        );

        setAlignment(Pos.CENTER);
        setSpacing(10);
        setStyle("-fx-background-color: #222222;");

        getChildren().addAll(buttonBar, gameView);
        playAgainButton.setOnAction(event -> startNewGame());

        gameLoop = new AnimationTimer() {

            @Override
            public void handle(long currentTime) {

                if (lastTime == 0) {
                    lastTime = currentTime;
                    return;
                }

                double dt = (currentTime - lastTime)
                        / 1_000_000_000.0;

                lastTime = currentTime;

                try {
                    gameModel.update(dt);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    stopGame();
                    return;
                } catch (ExecutionException exception) {
                    stopGame();
                    exception.printStackTrace();
                    return;
                }

                gameView.render(gameModel);

                if (gameModel.isGameOver()) {
                    playAgainButton.setVisible(true);
                    playAgainButton.setManaged(true);
                }
            }
        };
    }

    
    private void createNewRound() {

        gameModel = new GameModel(arenaProvider.get());

        gameController = new GameController(
                gameModel,
                gameView
        );

        gameView.render(gameModel);
    }

    // use the chosen arena
    public void startNewGame() {

        stopGame();

        createNewRound();

        playAgainButton.setVisible(false);
        playAgainButton.setManaged(false);

        Scene scene = getScene();

        if (scene != null) {
            gameController.initializeKeyBindings(scene);
        }

        gameView.requestFocus();

        gameLoop.start();
    }

    
    public void stopGame() {

        gameLoop.stop();

        if (gameModel != null) {
            gameModel.shutdown();
        }

        lastTime = 0;
    }

    public void setOnMainMenu(Runnable action) {

        mainMenuButton.setOnAction(event -> {

            stopGame();

            action.run();
        });
    }
}
