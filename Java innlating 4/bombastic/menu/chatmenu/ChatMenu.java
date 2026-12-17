
package bombastic.menu.chatmenu;

import java.util.function.Consumer;

import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;

public class ChatMenu extends VBox {

    private final TextArea messagesArea;
    private final ListView<String> usersList;
    private final TextField messageInput;
    private final Button sendButton;
    private final Button mainMenuButton;

    public ChatMenu() {

        
        messagesArea = new TextArea();
        messagesArea.setEditable(false);
        messagesArea.setWrapText(true);
        messagesArea.setPromptText("Chat messages appear here...");
        messagesArea.setPrefHeight(280);

        
        usersList = new ListView<>();
        usersList.setPrefWidth(150);
        usersList.setPrefHeight(280);

        
        Label messagesLabel = new Label("Messages");
        Label usersLabel = new Label("Online Players");

        VBox messagesBox = new VBox(8, messagesLabel, messagesArea);
        VBox usersBox = new VBox(8, usersLabel, usersList);

        HBox chatContent = new HBox(15, messagesBox, usersBox);

        HBox.setHgrow(messagesBox, Priority.ALWAYS);
        VBox.setVgrow(messagesArea, Priority.ALWAYS);
        VBox.setVgrow(usersList, Priority.ALWAYS);

        
        messageInput = new TextField();
        messageInput.setPromptText("Write a message...");

        sendButton = new Button("Send");
        sendButton.setPrefWidth(90);

        messageInput.setOnAction(event -> sendButton.fire());

        HBox inputArea = new HBox(10, messageInput, sendButton);
        inputArea.setAlignment(Pos.CENTER);

        HBox.setHgrow(messageInput, Priority.ALWAYS);

        
        mainMenuButton = new Button("Main Menu");
        mainMenuButton.setPrefWidth(180);

        setAlignment(Pos.CENTER);
        setSpacing(15);
        setPadding(new Insets(20));

        getChildren().addAll(
                chatContent,
                inputArea,
                mainMenuButton
        );

        VBox.setVgrow(chatContent, Priority.ALWAYS);
    }

    
    public void setOnSend(Consumer<String> action) {

        sendButton.setOnAction(event -> {
            String message = messageInput.getText().trim();

            if (!message.isEmpty()) {
                action.accept(message);
                messageInput.clear();
            }
        });
    }

    
    public void setOnMainMenu(Runnable action) {
        mainMenuButton.setOnAction(event -> action.run());
    }

    
    public void setMessages(ObservableList<String> messages) {
        messagesArea.setText(String.join("\n", messages));
    }

    
    public void setOnlineUsers(ObservableList<String> users) {
        usersList.setItems(users);
    }
}
