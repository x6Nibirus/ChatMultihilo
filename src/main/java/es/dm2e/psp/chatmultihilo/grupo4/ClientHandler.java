package es.dm2e.psp.chatmultihilo.grupo4;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;

public class ClientHandler extends Thread {
    private final Socket socket;
    private ObjectOutputStream out;
    private String alias;
    private boolean connected = false;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    public void sendPacket(ChatPacket packet) {
        try {
            if (out != null) {
                synchronized (out) {
                    out.writeObject(packet);
                    out.flush();
                }
            }
        } catch (IOException e) {
            System.out.println("Error al enviar el packet.");
        }
    }

    @Override
    public void run() {
        try (Socket s = this.socket;
             ObjectOutputStream oos = new ObjectOutputStream(s.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(s.getInputStream())) {

            this.out = oos;
            ChatPacket packet = (ChatPacket) in.readObject();

            if (packet.getType() == ChatPacketType.CONNECT) {
                String requestedAlias = packet.getFrom();

                if (Server.clients.containsKey(requestedAlias)) {
                    sendPacket(new ChatPacket(ChatPacketType.ERROR, "Alias ya en uso"));
                    return;
                }

                if (Server.clients.size() >= Server.maxClients) {
                    sendPacket(new ChatPacket(ChatPacketType.ERROR, "Server lleno"));
                    return;
                }

                this.alias = requestedAlias;
                this.connected = true;
                Server.clients.put(this.alias, this);

                sendPacket(packet);

                ChatPacket joined = new ChatPacket(ChatPacketType.USER_JOINED);
                joined.setFrom(this.alias);
                broadcast(joined);

                System.out.println("Usuario conectado: " + this.alias);
            }

            while (connected) {
                ChatPacket msg = (ChatPacket) in.readObject();
                if (msg != null) {
                    handlePacket(msg);
                }
            }
        } catch (Exception e) {
            if (connected) {
                System.err.println("Error en conexión de " + alias + ": " + e.getMessage());
            }
        } finally {
            desconectar();
        }
    }

    private void handlePacket(ChatPacket msg) {
        switch (msg.getType()) {
            case PUBLIC_MSG:
                broadcast(msg);
                break;

            case PRIVATE_MSG:
                ClientHandler dest = Server.clients.get(msg.getTo());
                if (dest != null && dest.connected) {
                    dest.sendPacket(msg);
                } else {
                    ChatPacket error = new ChatPacket(ChatPacketType.ERROR);
                    error.setText("El usuario '" + msg.getTo() + "' no existe o se ha desconectado.");
                    sendPacket(error);
                }
                break;
            case USER_LIST_REQ:
                ChatPacket resp = new ChatPacket(ChatPacketType.USER_LIST_RESP);
                ArrayList<String> activeUsers = new ArrayList<>();
                for (ClientHandler ch : Server.clients.values()) {
                    if (ch.connected && ch.alias != null) {
                        activeUsers.add(ch.alias);
                    }
                }
                resp.setUsers(activeUsers);
                sendPacket(resp);
                break;
            case USER_LEFT:
                System.out.println("Usuario desconectado: " + this.alias);
                connected = false;
                break;
            default:
                break;
        }
    }

    private void desconectar() {
        boolean wasConnected = this.connected;
        this.connected = false;

        if (wasConnected && alias != null) {
            Server.clients.remove(alias);
            ChatPacket left = new ChatPacket(ChatPacketType.USER_LEFT);
            left.setFrom(alias);
            broadcast(left);
            System.out.println("Usuario desconectado: " + alias);
        }
    }

    private void broadcast(ChatPacket packet) {
        for (ClientHandler ch : Server.clients.values()) {
            if (ch.alias != null && !ch.alias.equals(this.alias)) {
                ch.sendPacket(packet);
            }
        }
    }
}