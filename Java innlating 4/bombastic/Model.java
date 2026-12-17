
package bombastic;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;

public class Model {

    private final ObjectProperty<Background> background =
            new SimpleObjectProperty<>();

    private final StringProperty arena =
            new SimpleStringProperty("Arena 1");

    private final ObservableList<String> chatMessages =
            FXCollections.observableArrayList();

    private final ObservableList<String> onlineUsers =
            FXCollections.observableArrayList();

    public Model() {
        setBackground("bg1.png");
    }

    public ObjectProperty<Background> backgroundProperty() {
        return background;
    }

    public Background getBackground() {
        return background.get();
    }

    public void setBackground(String imageName) {
        Image image = new Image("file:resources/images/" + imageName);
        BackgroundImage backgroundImage = new BackgroundImage(
                image,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(1, 1, true, true, false, true)
        );

        background.set(new Background(backgroundImage));
    }

    public StringProperty arenaProperty() {
        return arena;
    }

    public String getArena() {
        return arena.get();
    }

    public void setArena(String arena) {
        this.arena.set(arena);
    }

    public ObservableList<String> getChatMessages() {
        return chatMessages;
    }

    public void addChatMessage(String message) {
        chatMessages.add(message);
    }

    public ObservableList<String> getOnlineUsers() {
        return onlineUsers;
    }
}
