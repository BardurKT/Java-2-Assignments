package bombastic.networking;

import java.io.Serializable;

// shared by server and clients
public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int LOGIN = 1;
    public static final int LOGIN_OK = 2;
    public static final int CHAT = 3;
    public static final int USERS = 4;
    public static final int NOTICE = 5;
    public static final int ERROR = 6;

    private final int type;
    private final String username;
    private final String text;
    private final String[] users;

    public Message(int type, String username, String text) {
        this(type, username, text, new String[0]);
    }

    public Message(int type, String username, String text, String[] users) {
        this.type = type;
        this.username = username;
        this.text = text;
        this.users = users;
    }

    public int getType() { return type; }
    public String getUsername() { return username; }
    public String getText() { return text; }
    public String[] getUsers() { return users; }
}
