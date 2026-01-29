package es.dm2e.psp.chatmultihilo.grupo4;

import java.io.ObjectInputStream;
import java.io.EOFException;
import java.net.SocketException;

public class ServerListener extends Thread {
    private final ObjectInputStream in;

    public ServerListener(ObjectInputStream in) {
        this.in = in;
    }

    @Override
    public void run() {
        try {
            while (true) {
                ChatPacket packet = (ChatPacket) in.readObject();
                if (packet == null) continue;

                switch (packet.getType()) {
                    case PUBLIC_MSG:
                        System.out.println("\n[" + packet.getFrom() + "]: " + packet.getText());
                        break;
                    case PRIVATE_MSG:
                        System.out.println("\n(Privado de " + packet.getFrom() + "): " + packet.getText());
                        break;
                    case USER_JOINED:
                        String name = (packet.getFrom() != null) ? packet.getFrom() : "Desconocido";
                        System.out.println("\n>>> " + name + " se ha unido al chat.");
                        break;
                    case USER_LEFT:
                        System.out.println("\n<<< " + packet.getFrom() + " ha abandonado el chat.");
                        break;
                    case USER_LIST_RESP:
                        System.out.println(" Usuarios conectados: " +
                                (packet.getUsers() != null ? String.join(", ", packet.getUsers()) : "ninguno"));
                        break;
                    case ERROR:
                        System.err.println("\n[ERROR] " + packet.getText());
                        break;
                    default:
                        break;
                }
                System.out.print("> ");
            }
        } catch (EOFException | SocketException e) {
            System.out.println("\nConexión finalizada con el servidor");
        } catch (Exception e) {
            System.err.println("\nError escuchando al servidor: " + e.getMessage());
        }
    }
}