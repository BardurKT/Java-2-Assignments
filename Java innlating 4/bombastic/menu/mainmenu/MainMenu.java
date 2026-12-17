
package bombastic.menu.mainmenu;


import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

public class MainMenu extends VBox {

    private final Button startButton;
    private final Button chatButton;
    private final Button settingsButton;
    private final Button exitButton;

    public MainMenu() {

        startButton = new Button("Start Game");
        chatButton = new Button("Chat");
        settingsButton = new Button("Settings");
        exitButton = new Button("Exit");

        double buttonWidth = 160;

        startButton.setPrefWidth(buttonWidth);
        chatButton.setPrefWidth(buttonWidth);
        settingsButton.setPrefWidth(buttonWidth);
        exitButton.setPrefWidth(buttonWidth);

        setAlignment(Pos.CENTER);
        setSpacing(15);

        getChildren().addAll(
                startButton,
                chatButton,
                settingsButton,
                exitButton
        );
    }

    // keep buttons inside this view
    public void setOnStart(Runnable action) {
        startButton.setOnAction(event -> action.run());
    }

    public void setOnChat(Runnable action) {
        chatButton.setOnAction(event -> action.run());
    }

    public void setOnSettings(Runnable action) {
        settingsButton.setOnAction(event -> action.run());
    }

    public void setOnExit(Runnable action) {
        exitButton.setOnAction(event -> action.run());
    }
}
