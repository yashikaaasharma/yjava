package com.yashika.neongrid.server;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Handles incoming network data from a client.
 * Author: Yashika Sharma
 */
public class ClientHandler implements Runnable {
    private final Socket socket;
    public final int playerId;
    
    private DataInputStream in;
    public DataOutputStream out;
    
    // Thread-safe queue for incoming inputs
    public final ConcurrentLinkedQueue<Byte> inputQueue = new ConcurrentLinkedQueue<>();
    
    public ClientHandler(Socket socket, int playerId) {
        this.socket = socket;
        this.playerId = playerId;
        try {
            in = new DataInputStream(socket.getInputStream());
            out = new DataOutputStream(socket.getOutputStream());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    @Override
    public void run() {
        try {
            while (!socket.isClosed()) {
                byte input = in.readByte();
                inputQueue.add(input);
            }
        } catch (IOException e) {
            System.out.println("Player " + playerId + " disconnected.");
        }
    }
}
