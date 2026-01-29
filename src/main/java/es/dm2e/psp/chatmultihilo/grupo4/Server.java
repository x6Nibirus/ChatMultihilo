package es.dm2e.psp.chatmultihilo.grupo4;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;

public class Server {
    public static Map<String, ClientHandler> clients = new ConcurrentHashMap<>();
    public static int maxClients;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Puerto del servidor (10000): ");
        String portStr = sc.nextLine();
        int port = portStr.isEmpty() ? 10000 : Integer.parseInt(portStr);

        System.out.print("Máximo de clientes (10): ");
        String maxStr = sc.nextLine();
        maxClients = maxStr.isEmpty() ? 10 : Integer.parseInt(maxStr);

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Servidor escuchando en puerto " + port);

            while (true) {
                Socket socket = serverSocket.accept();
                ClientHandler ch = new ClientHandler(socket);
                ch.start();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
