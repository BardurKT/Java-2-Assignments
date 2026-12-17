
package bombastic.menu.settingsmenu;

import java.util.function.Consumer;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.VBox;

public class SettingsMenu extends VBox {

    private final MenuButton backgroundMenu;
    private final MenuButton arenaMenu;
    private final Button mainMenuButton;

    public SettingsMenu() {

        
        backgroundMenu = new MenuButton("Background: Background 1");

        arenaMenu = new MenuButton("Arena: Arena 1");

        for (int i = 1; i <= 3; i++) {
            backgroundMenu.getItems().add(new MenuItem("Background " + i));
            arenaMenu.getItems().add(new MenuItem("Arena " + i));
        }

        mainMenuButton = new Button("Main Menu");

        double buttonWidth = 180;

        backgroundMenu.setPrefWidth(buttonWidth);
        arenaMenu.setPrefWidth(buttonWidth);
        mainMenuButton.setPrefWidth(buttonWidth);

        setAlignment(Pos.CENTER);
        setSpacing(15);

        getChildren().addAll(
                backgroundMenu,
                arenaMenu,
                mainMenuButton
        );
    }

    
    public void setOnBackgroundSelected(Consumer<String> action) {

        for (int i = 0; i < backgroundMenu.getItems().size(); i++) {
            MenuItem item = backgroundMenu.getItems().get(i);
            String fileName = "bg" + (i + 1) + ".png";
            item.setOnAction(event -> {
                backgroundMenu.setText("Background: " + item.getText());
                action.accept(fileName);
            });
        }
    }

    public void setOnArenaSelected(Consumer<String> action) {
        for (MenuItem item : arenaMenu.getItems()) {
            item.setOnAction(event -> {
                arenaMenu.setText("Arena: " + item.getText());
                action.accept(item.getText());
            });
        }
    }

    public void setOnMainMenu(Runnable action) {
        mainMenuButton.setOnAction(event -> action.run());
    }
}
