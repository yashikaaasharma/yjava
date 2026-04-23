package com.yashika.neongrid.shared;

/**
 * Shared constants for NeonGrid.
 * Author: Yashika Sharma
 */
public class Constants {
    public static final String GAME_TITLE = "NeonGrid";
    
    public static final int WINDOW_WIDTH = 1280;
    public static final int WINDOW_HEIGHT = 720;
    
    // Grid dimensions - Make it much larger for split screen cameras!
    public static final int GRID_WIDTH = 2500;
    public static final int GRID_HEIGHT = 2000;
    
    public static final int DEFAULT_PORT = 8999;
    
    // Game Modes
    public static final int MODE_LOCAL_BOT = 1;
    public static final int MODE_LOCAL_PVP = 2;
    public static final int MODE_NETWORK = 3;
    
    // Match States
    public static final int STATE_WAITING_FOR_INPUT = 0;
    public static final int STATE_PLAYING = 1;
    public static final int STATE_FINISHED = 2;
    
    // Bot Difficulties
    public static final int BOT_EASY = 1;
    public static final int BOT_MEDIUM = 2;
    public static final int BOT_HARD = 3;
    
    // Commands
    public static final byte CMD_STATE_UPDATE = 1;
    public static final byte CMD_MATCH_START = 2;
    public static final byte CMD_MATCH_END = 3;
    
    public static final byte INPUT_UP = 1;
    public static final byte INPUT_DOWN = 2;
    public static final byte INPUT_LEFT = 3;
    public static final byte INPUT_RIGHT = 4;
    public static final byte INPUT_BOOST = 5;
    
    public static final float BASE_SPEED = 200.0f; // Pixels per second
    public static final float BOOST_MULTIPLIER = 2.0f;
    
    public static final int TICK_RATE = 60; // 60 updates per second
}
