package bombastic.menu.loginmenu;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class LoginMenu extends VBox {
    private final TextField username = new TextField();
    private final TextField address = new TextField("localhost");
    private final TextField port = new TextField("8888");
    private final Button connect = new Button("Connect");
    private final Button mainMenu = new Button("Main Menu");
    private final Label status = new Label();

    public LoginMenu() {
        username.setPromptText("Username (1 to 30 characters)");
        username.setMaxWidth(300);
        address.setMaxWidth(300);
        port.setMaxWidth(300);
        status.setWrapText(true);
        status.setMaxWidth(450);
        status.setStyle("-fx-background-color: white; -fx-text-fill: #a00000; -fx-padding: 6;");
        setAlignment(Pos.CENTER);
        setSpacing(12);
        setPadding(new Insets(20));
        getChildren().addAll(new Label("Chat Login"), new Label("Username"), username,
                new Label("Server address"), address, new Label("Port"), port,
                connect, status, mainMenu);
        port.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) { connect.fire(); }
        });
    }

    public String getUsername() { return username.getText().trim(); }
    public String getAddress() { return address.getText().trim(); }
    public String getPort() { return port.getText().trim(); }

    public void setConnecting(boolean connecting) {
        connect.setDisable(connecting);
        username.setDisable(connecting);
        address.setDisable(connecting);
        port.setDisable(connecting);
        status.setText(connecting ? "Connecting..." : "");
    }

    public void setStatus(String text) { status.setText(text); }

    public void setOnConnect(final Runnable action) {
        connect.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) { action.run(); }
        });
    }

    public void setOnMainMenu(final Runnable action) {
        mainMenu.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) { action.run(); }
        });
    }
}
