package bombastic.networking;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Client {
    public interface Listener {
        void received(Client source, Message message);
        void disconnected(Client source, String reason);
    }

    // A single sender keeps chat messages in order.
    private final ExecutorService sender = Executors.newSingleThreadExecutor();
    private final Listener listener;
    private Socket socket;
    private ObjectOutputStream output;
    private boolean closed;

    public Client(Listener listener) { this.listener = listener; }

    public void connect(String address, int port, String username) {
        // Keep blocking socket calls off the JavaFX thread.
        Thread receiver = new Thread(() -> receiveMessages(address, port, username));
        receiver.start();
    }

    private void receiveMessages(String address, int port, String username) {
        try {
            Socket connection = new Socket(InetAddress.getByName(address), port);
            synchronized (this) {
                // The player may have left the login screen while connecting.
                if (closed) {
                    connection.close();
                    return;
                }
                socket = connection;
            }

            output = new ObjectOutputStream(connection.getOutputStream());
            output.flush();
            ObjectInputStream input = new ObjectInputStream(connection.getInputStream());
            logIn(input, username);

            while (true) {
                listener.received(this, readMessage(input));
            }
        } catch (IOException | ClassNotFoundException exception) {
            fail(exception.getMessage());
        } finally {
            close();
        }
    }

    private void logIn(ObjectInputStream input, String username)
            throws IOException, ClassNotFoundException {
        output.writeObject(new Message(Message.LOGIN, username, ""));
        output.flush();

        Message response = readMessage(input);
        if (response.getType() == Message.ERROR) {
            throw new IOException(response.getText());
        }
        if (response.getType() != Message.LOGIN_OK) {
            throw new IOException("The server did not accept the login.");
        }
        listener.received(this, response);
    }

    private Message readMessage(ObjectInputStream input)
            throws IOException, ClassNotFoundException {
        Object value = input.readObject();
        if (!(value instanceof Message)) {
            throw new IOException("The server sent an unknown object.");
        }
        return (Message) value;
    }

    public synchronized void send(String text) {
        if (!closed) {
            sender.execute(() -> sendMessage(text));
        }
    }

    private void sendMessage(String text) {
        try {
            output.writeObject(new Message(Message.CHAT, "", text));
            output.flush();
        } catch (IOException exception) {
            fail(exception.getMessage());
        }
    }

    private synchronized void fail(String reason) {
        if (closed) {
            return;
        }
        close();
        if (reason == null) {
            reason = "The server closed the connection.";
        }
        listener.disconnected(this, reason);
    }

    public synchronized void close() {
        if (closed) {
            return;
        }
        closed = true;
        if (socket != null) {
            try {
                socket.close();
            } catch (IOException exception) {
                System.err.println("Could not close connection: " + exception.getMessage());
            }
        }
        sender.shutdown();
    }
}
