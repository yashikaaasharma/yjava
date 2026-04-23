package com.yashika.neongrid.client;

import com.yashika.neongrid.shared.Constants;
import com.yashika.neongrid.shared.MatchEngine;
import com.yashika.neongrid.shared.PlayerState;
import com.badlogic.gdx.math.MathUtils;

/**
 * AI Controller for the local PvE Bot.
 * Author: Yashika Sharma
 */
public class BotAI {
    private final MatchEngine engine;
    private final int playerIndex; // 1 for Bot
    private final int difficulty;
    
    private float decisionTimer = 0;
    
    public BotAI(MatchEngine engine, int playerIndex, int difficulty) {
        this.engine = engine;
        this.playerIndex = playerIndex;
        this.difficulty = difficulty;
    }
    
    public void update(float delta) {
        if (engine.state != Constants.STATE_PLAYING) return;
        
        PlayerState p = engine.players[playerIndex];
        if (!p.alive) return;
        
        decisionTimer += delta;
        float decisionRate = 0.5f;
        if (difficulty == Constants.BOT_MEDIUM) decisionRate = 0.2f;
        if (difficulty == Constants.BOT_HARD) decisionRate = 0.05f; // Extremely fast reactions
        
        if (decisionTimer >= decisionRate) {
            decisionTimer = 0;
            makeDecision(p);
        }
    }
    
    private void makeDecision(PlayerState p) {
        // Measure distance to obstacle straight ahead
        float distForward = castRay(p.x, p.y, p.direction);
        
        // If an obstacle is close, must turn!
        float dangerDist = 100f; 
        if (difficulty == Constants.BOT_HARD) dangerDist = 150f;
        
        if (distForward < dangerDist) {
            // Check left and right of current direction
            byte dirA = getLeftTurn(p.direction);
            byte dirB = getRightTurn(p.direction);
            
            float distA = castRay(p.x, p.y, dirA);
            float distB = castRay(p.x, p.y, dirB);
            
            if (distA > distB) {
                engine.submitInput(playerIndex, dirA);
            } else {
                engine.submitInput(playerIndex, dirB);
            }
        } else {
            // Optional random wandering if easy/medium
            if (difficulty == Constants.BOT_EASY && MathUtils.randomBoolean(0.1f)) {
                 byte turn = MathUtils.randomBoolean() ? getLeftTurn(p.direction) : getRightTurn(p.direction);
                 engine.submitInput(playerIndex, turn);
            }
            
            // If Hard and safe, try to trap the player? Actually just staying alive is hard enough.
            // But let's add a slight homing instinct
            if (difficulty == Constants.BOT_HARD && MathUtils.randomBoolean(0.2f)) {
                PlayerState enemy = engine.players[0];
                if (p.direction == Constants.INPUT_UP || p.direction == Constants.INPUT_DOWN) {
                    if (enemy.x < p.x && castRay(p.x, p.y, Constants.INPUT_LEFT) > dangerDist) engine.submitInput(playerIndex, Constants.INPUT_LEFT);
                    else if (enemy.x > p.x && castRay(p.x, p.y, Constants.INPUT_RIGHT) > dangerDist) engine.submitInput(playerIndex, Constants.INPUT_RIGHT);
                } else {
                    if (enemy.y < p.y && castRay(p.x, p.y, Constants.INPUT_DOWN) > dangerDist) engine.submitInput(playerIndex, Constants.INPUT_DOWN);
                    else if (enemy.y > p.y && castRay(p.x, p.y, Constants.INPUT_UP) > dangerDist) engine.submitInput(playerIndex, Constants.INPUT_UP);
                }
            }
        }
    }
    
    // Returns distance to wall or trail
    private float castRay(float startX, float startY, byte dir) {
        float x = startX;
        float y = startY;
        float dist = 0;
        float step = 10f; // ray jump size for performance
        
        while (true) {
            if (dir == Constants.INPUT_UP) y += step;
            else if (dir == Constants.INPUT_DOWN) y -= step;
            else if (dir == Constants.INPUT_LEFT) x -= step;
            else if (dir == Constants.INPUT_RIGHT) x += step;
            
            dist += step;
            
            if (x < 0 || y < 0 || x >= Constants.GRID_WIDTH || y >= Constants.GRID_HEIGHT) return dist;
            if (engine.grid[(int)x][(int)y]) return dist;
            
            if (dist > 1000f) return dist; // safe limit
        }
    }
    
    private byte getLeftTurn(byte dir) {
        if (dir == Constants.INPUT_UP) return Constants.INPUT_LEFT;
        if (dir == Constants.INPUT_LEFT) return Constants.INPUT_DOWN;
        if (dir == Constants.INPUT_DOWN) return Constants.INPUT_RIGHT;
        return Constants.INPUT_UP; // RIGHT
    }
    
    private byte getRightTurn(byte dir) {
        if (dir == Constants.INPUT_UP) return Constants.INPUT_RIGHT;
        if (dir == Constants.INPUT_RIGHT) return Constants.INPUT_DOWN;
        if (dir == Constants.INPUT_DOWN) return Constants.INPUT_LEFT;
        return Constants.INPUT_UP; // LEFT
    }
}
