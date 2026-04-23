package com.yashika.neongrid.server;

import com.yashika.neongrid.shared.Constants;
import com.yashika.neongrid.shared.PlayerState;

import com.yashika.neongrid.shared.MatchEngine;

import java.io.IOException;
import java.util.List;

/**
 * Server wrapper for network game loop.
 * Author: Yashika Sharma
 */
public class GameLoop {
    private final List<ClientHandler> clients;
    private final MatchEngine engine;
    
    private boolean running = true;
    
    public GameLoop(List<ClientHandler> clients) {
        this.clients = clients;
        this.engine = new MatchEngine();
    }
    
    public void start() {
        broadcastMatchStart();
        
        long lastTime = System.nanoTime();
        final double nsPerTick = 1000000000.0 / Constants.TICK_RATE;
        double delta = 0;
        
        while (running) {
            long now = System.nanoTime();
            delta += (now - lastTime) / nsPerTick;
            lastTime = now;
            
            while (delta >= 1) {
                tick();
                delta--;
            }
            
            try {
                Thread.sleep(2); // Prevent 100% CPU usage
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
    
    private void tick() {
        float dt = 1.0f / Constants.TICK_RATE;
        
        // Reset inputs before reading queue
        engine.players[0].boosting = false;
        engine.players[1].boosting = false;
        
        for (int i = 0; i < clients.size(); i++) {
            ClientHandler handler = clients.get(i);
            while (!handler.inputQueue.isEmpty()) {
                byte input = handler.inputQueue.poll();
                engine.submitInput(i, input);
            }
        }
        
        engine.tick(dt);
        
        // Broadcast State
        broadcastState();
        
        if (engine.state == Constants.STATE_FINISHED) {
            running = false;
            broadcastMatchEnd(engine.matchWinner);
        }
    }
    
    private void broadcastMatchStart() {
        for (ClientHandler client : clients) {
            try {
                client.out.writeByte(Constants.CMD_MATCH_START);
                client.out.writeInt(client.playerId); // Tell client their ID
                client.out.flush();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    
    private void broadcastState() {
        for (ClientHandler client : clients) {
            try {
                client.out.writeByte(Constants.CMD_STATE_UPDATE);
                client.out.writeInt(engine.state);
                for (PlayerState p : engine.players) {
                    client.out.writeShort((short) p.x);
                    client.out.writeShort((short) p.y);
                    client.out.writeByte(p.direction);
                    client.out.writeBoolean(p.alive);
                }
                client.out.flush();
            } catch (IOException e) {
                // Handle client disconnect gracefully if needed
            }
        }
    }
    
    private void broadcastMatchEnd(int winnerId) {
        for (ClientHandler client : clients) {
            try {
                client.out.writeByte(Constants.CMD_MATCH_END);
                client.out.writeInt(winnerId);
                client.out.flush();
            } catch (IOException e) { }
        }
        System.out.println("Match ended!");
    }
}
