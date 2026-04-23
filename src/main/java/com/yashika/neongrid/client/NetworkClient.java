package com.yashika.neongrid.client;

import com.yashika.neongrid.shared.Constants;
import com.yashika.neongrid.shared.PlayerState;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Handles communication with the NeonServer.
 * Author: Yashika Sharma
 */
public class NetworkClient {
    private final NeonGridGame game;
    private Socket socket;
    public DataOutputStream out;
    private DataInputStream in;
    
    private final AtomicBoolean connected = new AtomicBoolean(false);
    private Thread listenThread;
    
    public int myPlayerId;
    
    // Thread-safe state for rendering
    public final PlayerState[] currentPlayers = new PlayerState[2];
    public boolean matchStarted = false;
    public int matchWinner = -1;
    
    public NetworkClient(NeonGridGame game) {
        this.game = game;
        currentPlayers[0] = new PlayerState(1);
        currentPlayers[1] = new PlayerState(2);
    }
    
    public boolean connect(String ipHost) {
        try {
            socket = new Socket(ipHost, Constants.DEFAULT_PORT);
            socket.setTcpNoDelay(true);
            out = new DataOutputStream(socket.getOutputStream());
            in = new DataInputStream(socket.getInputStream());
            connected.set(true);
            
            listenThread = new Thread(this::listenLoop);
            listenThread.start();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private void listenLoop() {
        try {
            while (connected.get()) {
                byte cmd = in.readByte();
                if (cmd == Constants.CMD_MATCH_START) {
                    myPlayerId = in.readInt();
                    matchStarted = true;
                } else if (cmd == Constants.CMD_STATE_UPDATE) {
                    int stateFlag = in.readInt();
                    game.matchState = stateFlag;
                    
                    // Update P1
                    currentPlayers[0].x = in.readShort();
                    currentPlayers[0].y = in.readShort();
                    currentPlayers[0].direction = in.readByte();
                    currentPlayers[0].alive = in.readBoolean();
                    
                    // Update P2
                    currentPlayers[1].x = in.readShort();
                    currentPlayers[1].y = in.readShort();
                    currentPlayers[1].direction = in.readByte();
                    currentPlayers[1].alive = in.readBoolean();
                } else if (cmd == Constants.CMD_MATCH_END) {
                    matchWinner = in.readInt();
                }
            }
        } catch (IOException e) {
            System.out.println("Disconnected from server.");
            connected.set(false);
        }
    }
    
    public void sendInput(byte inputCode) {
        if (!connected.get() || out == null) return;
        try {
            out.writeByte(inputCode);
            out.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public void disconnect() {
        connected.set(false);
        if (socket != null && !socket.isClosed()) {
            try { socket.close(); } catch (IOException e) { }
        }
    }
}
