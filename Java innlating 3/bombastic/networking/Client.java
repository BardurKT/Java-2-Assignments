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

    private final ExecutorService sender = Executors.newFixedThreadPool(1);
    private final Listener listener;
    private Socket socket;
    private ObjectOutputStream output;
    private boolean closed;

    public Client(Listener listener) { this.listener = listener; }

    public void connect(final String address, final int port, final String username) {
        // connect and read away from JavaFX
        Thread receiver = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Socket connection = new Socket(InetAddress.getByName(address), port);
                    synchronized (Client.this) {
                        if (closed) {
                            connection.close();
                            return;
                        }
                        socket = connection;
                    }
                    output = new ObjectOutputStream(connection.getOutputStream());
                    output.flush();
                    ObjectInputStream input = new ObjectInputStream(connection.getInputStream());
                    output.writeObject(new Message(Message.LOGIN, username, ""));
                    output.flush();
                    Message response = readMessage(input);
                    if (response.getType() != Message.LOGIN_OK) {
                        throw new IOException(response.getType() == Message.ERROR
                                ? response.getText() : "The server did not accept the login.");
                    }
                    listener.received(Client.this, response);
                    while (true) {
                        listener.received(Client.this, readMessage(input));
                    }
                } catch (IOException | ClassNotFoundException exception) {
                    fail(exception.getMessage());
                } finally {
                    close();
                }
            }
        });
        receiver.start();
    }

    private Message readMessage(ObjectInputStream input)
            throws IOException, ClassNotFoundException {
        Object value = input.readObject();
        if (!(value instanceof Message)) {
            throw new IOException("The server sent an unknown object.");
        }
        return (Message) value;
    }

    public synchronized void send(final String text) {
        if (closed) {
            return;
        }
        // send msgs in order off JavaFX
        sender.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    output.writeObject(new Message(Message.CHAT, "", text));
                    output.flush();
                } catch (IOException exception) {
                    fail(exception.getMessage());
                }
            }
        });
    }

    private synchronized void fail(String reason) {
        if (!closed) {
            close();
            listener.disconnected(this,
                    reason == null ? "The server closed the connection." : reason);
        }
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
