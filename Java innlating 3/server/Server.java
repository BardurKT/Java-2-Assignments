package server;

import bombastic.networking.Message;
import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class Server {
    private final ArrayList<ClientHandler> connections = new ArrayList<>();
    private ServerSocket serverSocket;
    private boolean stopped;

    // accept clients on main thread
    public void start(int port) throws IOException {
        synchronized (this) {
            if (stopped || serverSocket != null) {
                throw new IllegalStateException("This server cannot be started again.");
            }
            serverSocket = new ServerSocket(port);
        }
        System.out.println("Bombastic chat server listening on port " + port);
        try {
            while (true) {
                Socket socket = serverSocket.accept();
                synchronized (this) {
                    if (stopped) {
                        socket.close();
                        break;
                    }
                    ClientHandler handler = new ClientHandler(socket);
                    connections.add(handler);
                    // read each client on its own
                    new Thread(handler).start();
                }
            }
        } catch (IOException exception) {
            synchronized (this) {
                if (!stopped) {
                    throw exception;
                }
            }
        } finally {
            stop();
        }
    }

    public synchronized void stop() {
        stopped = true;
        if (serverSocket != null) {
            try {
                serverSocket.close();
            } catch (IOException exception) {
                System.err.println("Could not close server: " + exception.getMessage());
            }
        }
        for (ClientHandler client : connections) {
            client.close();
        }
        connections.clear();
    }

    // sync logins and msgs
    private synchronized boolean login(ClientHandler client, Message message)
            throws IOException {
        String name = message.getUsername();
        if (message.getType() != Message.LOGIN || name == null
                || name.trim().isEmpty() || name.trim().length() > 30
                || name.contains("\n") || name.contains("\r")) {
            client.send(new Message(Message.ERROR, "", "Enter a username of 1 to 30 characters."));
            return false;
        }
        name = name.trim();
        for (ClientHandler other : connections) {
            if (name.equalsIgnoreCase(other.username)) {
                client.send(new Message(Message.ERROR, "", "That username is already connected."));
                return false;
            }
        }
        if (stopped || !connections.contains(client)) {
            return false;
        }
        client.send(new Message(Message.LOGIN_OK, name, "Connected."));
        client.username = name;
        broadcast(new Message(Message.NOTICE, "", name + " joined the chat."));
        broadcastUsers();
        System.out.println(name + " joined the chat.");
        return true;
    }

    private synchronized void chat(ClientHandler client, Message message) throws IOException {
        if (message.getType() != Message.CHAT || message.getText() == null) {
            throw new IOException("Expected a chat message.");
        }
        String text = message.getText().trim();
        if (!text.isEmpty()) {
            if (text.length() > 2000) {
                client.send(new Message(Message.ERROR, "", "Messages may contain at most 2000 characters."));
            } else {
                // use the name from login
                broadcast(new Message(Message.CHAT, client.username, text));
            }
        }
    }

    private synchronized void broadcast(Message message) {
        for (ClientHandler client : connections) {
            if (client.username != null) {
                try {
                    client.send(message);
                } catch (IOException exception) {
                    // wake reader to remove client
                    client.close();
                }
            }
        }
    }

    private synchronized void broadcastUsers() {
        ArrayList<String> names = new ArrayList<>();
        for (ClientHandler client : connections) {
            if (client.username != null) {
                names.add(client.username);
            }
        }
        String[] users = new String[names.size()];
        for (int i = 0; i < users.length; i++) {
            users[i] = names.get(i);
        }
        broadcast(new Message(Message.USERS, "", "", users));
    }

    private synchronized void remove(ClientHandler client) {
        if (connections.remove(client) && client.username != null && !stopped) {
            broadcast(new Message(Message.NOTICE, "", client.username + " left the chat."));
            broadcastUsers();
            System.out.println(client.username + " left the chat.");
        }
    }

    private class ClientHandler implements Runnable {
        private final Socket socket;
        private ObjectOutputStream output;
        private String username;

        ClientHandler(Socket socket) { this.socket = socket; }

        @Override
        public void run() {
            try {
                // send header before reading
                output = new ObjectOutputStream(socket.getOutputStream());
                output.flush();
                ObjectInputStream input = new ObjectInputStream(socket.getInputStream());
                if (!login(this, readMessage(input))) {
                    return;
                }
                while (true) {
                    chat(this, readMessage(input));
                }
            } catch (EOFException exception) {
                // client left the chat
            } catch (IOException | ClassNotFoundException exception) {
                System.err.println("Client disconnected: " + exception.getMessage());
            } finally {
                close();
                remove(this);
            }
        }

        private Message readMessage(ObjectInputStream input)
                throws IOException, ClassNotFoundException {
            Object value = input.readObject();
            if (!(value instanceof Message)) {
                throw new IOException("Expected a Message object.");
            }
            return (Message) value;
        }

        private void send(Message message) throws IOException {
            // send one msg at a time
            output.writeObject(message);
            output.flush();
        }

        private void close() {
            try {
                // close socket and streams
                socket.close();
            } catch (IOException exception) {
                System.err.println("Could not close client: " + exception.getMessage());
            }
        }
    }
}
