package bombastic.menu.chatmenu;

import bombastic.Model;
import bombastic.menu.loginmenu.LoginMenu;
import bombastic.networking.Client;
import bombastic.networking.Message;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.scene.Scene;

public class ChatController implements Client.Listener {
    private final ChatMenu view;
    private final LoginMenu loginView;
    private final Scene scene;
    private final Model model;
    private Client client;
    private boolean connected;

    public ChatController(Model model, final Runnable onMainMenu) {
        this.model = model;
        view = new ChatMenu();
        loginView = new LoginMenu();
        scene = new Scene(loginView, 600, 400);
        view.backgroundProperty().bind(model.backgroundProperty());
        loginView.backgroundProperty().bind(model.backgroundProperty());
        view.setMessages(model.getChatMessages());
        model.getChatMessages().addListener(new ListChangeListener<String>() {
            @Override
            public void onChanged(Change<? extends String> change) {
                view.setMessages(model.getChatMessages());
            }
        });
        view.setOnlineUsers(model.getOnlineUsers());
        view.setOnSend(this::sendMessage);
        Runnable leave = () -> {
            close();
            onMainMenu.run();
        };
        view.setOnMainMenu(leave);
        loginView.setOnMainMenu(leave);
        loginView.setOnConnect(this::connect);
    }

    public void showLogin() {
        close();
        loginView.setConnecting(false);
        scene.setRoot(loginView);
    }

    private void connect() {
        final String username = loginView.getUsername();
        final String address = loginView.getAddress();
        final int port;
        try {
            port = Integer.parseInt(loginView.getPort());
            if (port < 1 || port > 65535) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException exception) {
            loginView.setStatus("Login failed: enter a port between 1 and 65535.");
            return;
        }
        if (username.isEmpty() || username.length() > 30 || address.isEmpty()
                || username.contains("\n") || username.contains("\r")) {
            loginView.setStatus("Login failed: enter a username of 1 to 30 characters and a server address.");
            return;
        }
        close();
        loginView.setConnecting(true);
        client = new Client(this);
        client.connect(address, port, username);
    }

    @Override
    public void received(Client source, Message message) {
        Platform.runLater(() -> {
            // A previous connection may still have messages queued.
            if (client == source) {
                handleMessage(message);
            }
        });
    }

    @Override
    public void disconnected(Client source, String reason) {
        Platform.runLater(() -> showDisconnect(source, reason));
    }

    private void showDisconnect(Client source, String reason) {
        if (client != source) {
            return;
        }

        String prefix = "Login failed: ";
        if (connected) {
            prefix = "Disconnected: ";
        }
        showLogin();
        loginView.setStatus(prefix + reason);
    }

    private void handleMessage(Message message) {
        switch (message.getType()) {
            case Message.LOGIN_OK:
                connected = true;
                model.getChatMessages().clear();
                model.getOnlineUsers().clear();
                loginView.setConnecting(false);
                scene.setRoot(view);
                break;
            case Message.CHAT:
                model.addChatMessage(message.getUsername() + ": " + message.getText());
                break;
            case Message.USERS:
                model.getOnlineUsers().clear();
                for (String name : message.getUsers()) {
                    model.getOnlineUsers().add(name);
                }
                break;
            case Message.NOTICE:
            case Message.ERROR:
                model.addChatMessage("Server: " + message.getText());
                break;
            default:
                model.addChatMessage("Server: unknown message type.");
                break;
        }
    }

    private void sendMessage(String message) {
        if (!connected || client == null) {
            return;
        }
        if (message.length() > 2000) {
            model.addChatMessage("Server: messages may contain at most 2000 characters.");
        } else {
            client.send(message);
        }
    }

    public void close() {
        connected = false;
        if (client != null) {
            client.close();
            client = null;
        }
        model.getOnlineUsers().clear();
    }

    public Scene getScene() { return scene; }
}
