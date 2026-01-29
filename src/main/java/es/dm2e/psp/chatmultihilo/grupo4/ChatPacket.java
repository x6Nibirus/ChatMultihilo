package es.dm2e.psp.chatmultihilo.grupo4;

import java.io.Serializable;
import java.lang.reflect.Constructor;
import java.util.List;

public class ChatPacket implements Serializable {
    private ChatPacketType type;
    private String from;
    private String to;
    private String text;
    private List<String> users;

    public ChatPacket(ChatPacketType type) {
        this.type = type;
    }

    public ChatPacket(ChatPacketType type, String text) {
        this.type = type;
        this.text = text;
    }

    public ChatPacket(ChatPacketType type, String from, String text) {
        this.type = type;
        this.from = from;
        this.text = text;
    }


    public ChatPacketType getType() {
        return type;
    }

    public void setType(ChatPacketType type) {
        this.type = type;
    }

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public List<String> getUsers() {
        return users;
    }

    public void setUsers(List<String> users) {
        this.users = users;
    }
}