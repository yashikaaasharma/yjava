package com.yashika.neongrid.shared;

public class MatchEngine {
    public final PlayerState[] players;
    public final boolean[][] grid;
    
    public int state = Constants.STATE_WAITING_FOR_INPUT;
    public int matchWinner = -1; // -1 none, 0 draw, 1 P1, 2 P2
    
    public MatchEngine() {
        players = new PlayerState[2];
        grid = new boolean[Constants.GRID_WIDTH][Constants.GRID_HEIGHT];
        
        // Init Player 1
        players[0] = new PlayerState(1);
        players[0].x = Constants.GRID_WIDTH / 4f;
        players[0].y = Constants.GRID_HEIGHT / 2.0f;
        players[0].direction = Constants.INPUT_RIGHT;
        
        // Init Player 2
        players[1] = new PlayerState(2);
        players[1].x = Constants.GRID_WIDTH * 0.75f;
        players[1].y = Constants.GRID_HEIGHT / 2.0f;
        players[1].direction = Constants.INPUT_LEFT;
    }
    
    // Call this specifically when inputs are received to unlock the match
    public void submitInput(int playerIndex, byte input) {
        if (state == Constants.STATE_WAITING_FOR_INPUT) {
            if (input >= Constants.INPUT_UP && input <= Constants.INPUT_RIGHT) {
                state = Constants.STATE_PLAYING;
            }
        }
        
        if (state == Constants.STATE_PLAYING) {
            PlayerState p = players[playerIndex];
            if (input == Constants.INPUT_BOOST) {
                p.boosting = true;
            } else if (input >= Constants.INPUT_UP && input <= Constants.INPUT_RIGHT) {
                // Prevent 180 turns
                if (p.direction == Constants.INPUT_UP && input == Constants.INPUT_DOWN) return;
                if (p.direction == Constants.INPUT_DOWN && input == Constants.INPUT_UP) return;
                if (p.direction == Constants.INPUT_LEFT && input == Constants.INPUT_RIGHT) return;
                if (p.direction == Constants.INPUT_RIGHT && input == Constants.INPUT_LEFT) return;
                
                p.direction = input;
            }
        }
    }
    
    public void tick(float dt) {
        if (state != Constants.STATE_PLAYING) return;
        
        for (PlayerState p : players) {
            if (!p.alive) continue;
            
            float speed = p.boosting ? Constants.BASE_SPEED * Constants.BOOST_MULTIPLIER : Constants.BASE_SPEED;
            float moveDist = speed * dt;
            
            float oldX = p.x;
            float oldY = p.y;
            
            if (p.direction == Constants.INPUT_UP) p.y += moveDist;
            else if (p.direction == Constants.INPUT_DOWN) p.y -= moveDist;
            else if (p.direction == Constants.INPUT_LEFT) p.x -= moveDist;
            else if (p.direction == Constants.INPUT_RIGHT) p.x += moveDist;
            
            // Map to grid
            int samples = (int) Math.ceil(moveDist);
            for (int s = 1; s <= samples; s++) {
                float lerpX = oldX + (p.x - oldX) * ((float) s / samples);
                float lerpY = oldY + (p.y - oldY) * ((float) s / samples);
                
                int ix = (int) lerpX;
                int iy = (int) lerpY;
                
                // Wall Collision
                if (ix < 0 || iy < 0 || ix >= Constants.GRID_WIDTH || iy >= Constants.GRID_HEIGHT) {
                    p.alive = false;
                    break;
                }
                
                if (ix == p.lastIx && iy == p.lastIy) {
                    continue; // Still in the same pixel, skip
                }
                
                // Trail Collision
                if (grid[ix][iy]) {
                    p.alive = false;
                    break;
                }
                
                // Mark Trail
                grid[ix][iy] = true;
                p.lastIx = ix;
                p.lastIy = iy;
                
                // Clear diminishing tail
                if (p.histCount == PlayerState.MAX_TRAIL_LENGTH) {
                    int tailIndex = p.histHead; // Current head will overwrite the oldest
                    int eraseX = p.histX[tailIndex];
                    int eraseY = p.histY[tailIndex];
                    grid[eraseX][eraseY] = false;
                }
                
                p.addHistory(ix, iy);
            }
        }
        
        if (!players[0].alive || !players[1].alive) {
            state = Constants.STATE_FINISHED;
            if (players[0].alive && !players[1].alive) matchWinner = 1;
            else if (players[1].alive && !players[0].alive) matchWinner = 2;
            else matchWinner = 0; // Draw
        }
    }
}
