package com.yashika.neongrid.server;

import com.yashika.neongrid.shared.Constants;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles accepting client connections.
 * Author: Yashika Sharma
 */
public class NeonServer {
    private ServerSocket serverSocket;
    private final List<ClientHandler> clients = new ArrayList<>();
    
    public void start() {
        try {
            serverSocket = new ServerSocket(Constants.DEFAULT_PORT);
            System.out.println("Server listening on port " + Constants.DEFAULT_PORT);
            
            while (clients.size() < 2) {
                Socket socket = serverSocket.accept();
                socket.setTcpNoDelay(true);
                System.out.println("Client connected: " + socket.getInetAddress());
                
                int playerId = clients.size() + 1;
                ClientHandler handler = new ClientHandler(socket, playerId);
                clients.add(handler);
                
                new Thread(handler).start();
            }
            
            System.out.println("2 Players connected! Starting GameLoop...");
            GameLoop gameLoop = new GameLoop(clients);
            gameLoop.start();
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
