package es.dm2e.psp.chatmultihilo.grupo4;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            System.out.print("Servidor (localhost): ");
            String host = sc.nextLine();
            if (host.isEmpty()) host = "localhost";

            System.out.print("Puerto (10000): ");
            String portStr = sc.nextLine();
            int port = portStr.isEmpty() ? 10000 : Integer.parseInt(portStr);

            String alias;

            do {
                System.out.print("Alias: ");
                alias = sc.nextLine();
            } while (alias.isBlank() || alias.contains(" "));

            try (Socket socket = new Socket(host, port);
                 ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

                ChatPacket connect = new ChatPacket(ChatPacketType.CONNECT);
                connect.setFrom(alias);
                out.writeObject(connect);
                out.flush();

                ChatPacket response = (ChatPacket) in.readObject();
                if (response.getType() == ChatPacketType.ERROR) {
                    System.out.println("Error: " + response.getText());
                    return;
                }

                new ServerListener(in).start();

                while (true) {
                    String line = sc.nextLine();
                    String lineUpper = line.toUpperCase();

                    if (lineUpper.startsWith("\\DISCONNECT")) {
                        out.writeObject(new ChatPacket(ChatPacketType.USER_LEFT));
                        break;
                    }

                    else if (lineUpper.startsWith("\\ALL ")) {
                        ChatPacket msg = new ChatPacket(ChatPacketType.PUBLIC_MSG, alias, line.substring(5));
                        out.writeObject(msg);
                        out.flush();
                    }

                    else if (lineUpper.startsWith("\\PRIVATE ")) {
                        String[] parts = line.split(" ", 3);

                        if (parts.length < 3 || parts[1].isBlank() || parts[2].isBlank()) {
                            System.out.println("Error: Formato incompleto.");
                            System.out.println("Uso: \\PRIVATE <usuario> <mensaje>");
                        }
                        else if (parts[1].equalsIgnoreCase(alias)) {
                            System.out.println("Error: No puedes enviarte un mensaje privado a ti mismo.");
                        }
                        else {
                            ChatPacket msg = new ChatPacket(ChatPacketType.PRIVATE_MSG);
                            msg.setFrom(alias);
                            msg.setTo(parts[1]);
                            msg.setText(parts[2]);
                            out.writeObject(msg);
                            out.flush();
                        }
                    }
                    else if (lineUpper.equals("\\LISTUSERS")) {
                        out.writeObject(new ChatPacket(ChatPacketType.USER_LIST_REQ));
                        out.flush();
                    }
                    else {
                        System.out.println("Comando incorrecto o falta espacio tras el comando.");
                    }
                }

            }

        } catch (EOFException e) {
            System.out.println("Conexión cerrada por el servidor.");
        } catch (Exception e) {
            System.err.println("Error en el cliente: " + e.getMessage());
            e.printStackTrace();
        }
    }
}