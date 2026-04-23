package com.yashika.neongrid.client;

import com.badlogic.gdx.Game;
import com.yashika.neongrid.shared.Constants;
import com.yashika.neongrid.shared.MatchEngine;

/**
 * Main LibGDX Application for NeonGrid.
 * Author: Yashika Sharma
 */
public class NeonGridGame extends Game {
    public MainMenuScreen mainMenuScreen;
    public GameScreen gameScreen;
    public SettingsScreen settingsScreen;
    public NetworkClient networkClient;
    
    // Theme Colors
    public com.badlogic.gdx.graphics.Color p1Color = new com.badlogic.gdx.graphics.Color(0.1f, 1.0f, 0.9f, 1f); // Cyan default
    public com.badlogic.gdx.graphics.Color p2Color = new com.badlogic.gdx.graphics.Color(1.0f, 0.1f, 0.6f, 1f); // Pink default
    
    // Shared Local Game State
    public int gameMode = Constants.MODE_NETWORK;
    public int botDifficulty = Constants.BOT_MEDIUM;
    public MatchEngine localEngine;
    
    public int matchState = Constants.STATE_WAITING_FOR_INPUT;
    
    @Override
    public void create() {
        ProceduralAudio.init();
        networkClient = new NetworkClient(this);
        mainMenuScreen = new MainMenuScreen(this);
        setScreen(mainMenuScreen);
    }
    
    @Override
    public void dispose() {
        ProceduralAudio.dispose();
        if (networkClient != null) {
            networkClient.disconnect();
        }
        if (mainMenuScreen != null) mainMenuScreen.dispose();
        if (gameScreen != null) gameScreen.dispose();
        super.dispose();
    }
}
