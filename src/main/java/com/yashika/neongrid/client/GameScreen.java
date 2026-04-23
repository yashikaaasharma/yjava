package com.yashika.neongrid.client;

import com.yashika.neongrid.shared.Constants;
import com.yashika.neongrid.shared.MatchEngine;
import com.yashika.neongrid.shared.PlayerState;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import java.util.LinkedList;
import java.util.List;

/**
 * Handles rendering the game arena with support for Offline, Bot, and Network modes,
 * including Split-Screen rendering for Local PvP.
 * Author: Yashika Sharma
 */
public class GameScreen extends ScreenAdapter {
    private final NeonGridGame game;
    private final ShapeRenderer sr;
    private final SpriteBatch batch;
    private BitmapFont font;
    
    // Viewports and Cameras
    private OrthographicCamera cam1;
    private OrthographicCamera cam2;
    private Viewport viewport1;
    private Viewport viewport2;
    private Viewport uiViewport; // 1:1 screen mapping for UI text
    
    private Color p1Color;
    private Color p2Color;
    
    private final List<Vector2> p1Trail = new LinkedList<>();
    private final List<Vector2> p2Trail = new LinkedList<>();
    
    private boolean crashPlayed = false;
    
    private BotAI botAI;
    
    public GameScreen(NeonGridGame game) {
        this.game = game;
        this.sr = new ShapeRenderer();
        this.batch = new SpriteBatch();
        
        generateFont();
        setupViewports();
        
        p1Color = game.p1Color;
        p2Color = game.p2Color;
        
        if (game.gameMode == Constants.MODE_LOCAL_BOT) {
            game.localEngine = new MatchEngine();
            botAI = new BotAI(game.localEngine, 1, game.botDifficulty);
        } else if (game.gameMode == Constants.MODE_LOCAL_PVP) {
            game.localEngine = new MatchEngine();
        }
    }
    
    private void generateFont() {
        try {
            FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("font.ttf"));
            FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
            parameter.size = 32;
            parameter.color = Color.WHITE;
            parameter.shadowColor = Color.BLACK;
            parameter.shadowOffsetX = 2;
            parameter.shadowOffsetY = 2;
            font = generator.generateFont(parameter);
            generator.dispose();
        } catch (Exception e) {
            System.out.println("Could not load FreeType font. Falling back to default.");
            font = new BitmapFont(); 
            font.getData().setScale(2f);
        }
    }
    
    private void setupViewports() {
        cam1 = new OrthographicCamera();
        cam2 = new OrthographicCamera();
        
        // 1280x720 aspect ratio reference for rendering tracking view
        float aspectWidth = 1280;
        float aspectHeight = 720;
        
        if (game.gameMode == Constants.MODE_LOCAL_PVP) {
            // Split Screen Top/Bottom
            viewport1 = new FitViewport(aspectWidth, aspectHeight, cam1);
            viewport2 = new FitViewport(aspectWidth, aspectHeight, cam2);
        } else {
            // Single view
            viewport1 = new FitViewport(aspectWidth, aspectHeight, cam1);
        }
        
        uiViewport = new ScreenViewport();
    }
    
    @Override
    public void resize(int width, int height) {
        uiViewport.update(width, height, true);
        if (game.gameMode == Constants.MODE_LOCAL_PVP) {
            viewport1.update(width, height / 2, false);
            viewport1.setScreenY(height / 2);
            
            viewport2.update(width, height / 2, false);
            viewport2.setScreenY(0);
        } else {
            viewport1.update(width, height, true);
        }
    }
    
    @Override
    public void render(float delta) {
        handleLocalLogic(delta);
        handleInput();
        
        Gdx.gl.glClearColor(0.02f, 0.02f, 0.05f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        
        PlayerState p1 = getP1();
        PlayerState p2 = getP2();
        
        if (p1 == null || p2 == null) {
            drawUI("WAITING FOR MATCH START...");
            return;
        }
        
        updateTrails(p1, p2);
        
        // Render View 1 (P1 Tracking)
        cam1.position.set(p1.x, p1.y, 0);
        
        // Clamp camera strictly to grid bounds so it doesn't show black void
        float camW = viewport1.getWorldWidth() / 2f;
        float camH = viewport1.getWorldHeight() / 2f;
        cam1.position.x = Math.max(camW, Math.min(Constants.GRID_WIDTH - camW, cam1.position.x));
        cam1.position.y = Math.max(camH, Math.min(Constants.GRID_HEIGHT - camH, cam1.position.y));
        cam1.update();
        
        viewport1.apply();
        sr.setProjectionMatrix(cam1.combined);
        drawWorld(p1, p2);
        
        // Render View 2 (P2 Tracking) if Split Screen
        if (game.gameMode == Constants.MODE_LOCAL_PVP) {
            cam2.position.set(p2.x, p2.y, 0);
            cam2.position.x = Math.max(camW, Math.min(Constants.GRID_WIDTH - camW, cam2.position.x));
            cam2.position.y = Math.max(camH, Math.min(Constants.GRID_HEIGHT - camH, cam2.position.y));
            cam2.update();
            
            viewport2.apply();
            sr.setProjectionMatrix(cam2.combined);
            drawWorld(p1, p2);
        }
        
        // Render Global UI
        uiViewport.apply();
        batch.setProjectionMatrix(uiViewport.getCamera().combined);
        drawUIOverlay();
    }
    
    private void handleLocalLogic(float delta) {
        if (game.gameMode == Constants.MODE_LOCAL_BOT) {
            if (botAI != null) botAI.update(delta);
            game.localEngine.tick(delta);
            game.matchState = game.localEngine.state;
        } else if (game.gameMode == Constants.MODE_LOCAL_PVP) {
            game.localEngine.tick(delta);
            game.matchState = game.localEngine.state;
        }
    }
    
    private void drawWorld(PlayerState p1, PlayerState p2) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        
        sr.begin(ShapeRenderer.ShapeType.Filled);
        
        // Draw Grid Lines (Dynamic based on camera)
        sr.setColor(new Color(0.1f, 0.1f, 0.3f, 0.2f));
        for(float x=0; x<=Constants.GRID_WIDTH; x+=40) sr.rectLine(x, 0, x, Constants.GRID_HEIGHT, 2);
        for(float y=0; y<=Constants.GRID_HEIGHT; y+=40) sr.rectLine(0, y, Constants.GRID_WIDTH, y, 2);
        
        // Draw Trails
        sr.setColor(new Color(p1Color.r, p1Color.g, p1Color.b, 0.6f));
        drawTrail(p1Trail, p1Color);
        
        sr.setColor(new Color(p2Color.r, p2Color.g, p2Color.b, 0.6f));
        drawTrail(p2Trail, p2Color);
        
        // Draw Bikes
        if (p1.alive) renderBike(p1, p1Color);
        if (p2.alive) renderBike(p2, p2Color);
        
        // Outer boundaries deadly glow
        sr.setColor(new Color(1f, 0.2f, 0.2f, 0.5f));
        sr.rectLine(0, 0, Constants.GRID_WIDTH, 0, 15);
        sr.rectLine(0, Constants.GRID_HEIGHT, Constants.GRID_WIDTH, Constants.GRID_HEIGHT, 15);
        sr.rectLine(0, 0, 0, Constants.GRID_HEIGHT, 15);
        sr.rectLine(Constants.GRID_WIDTH, 0, Constants.GRID_WIDTH, Constants.GRID_HEIGHT, 15);
        
        sr.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }
    
    private void drawUIOverlay() {
        batch.begin();
        float cx = uiViewport.getWorldWidth() / 2f;
        float cy = uiViewport.getWorldHeight() / 2f;
        
        if (game.matchState == Constants.STATE_WAITING_FOR_INPUT) {
            font.draw(batch, "PRESS ANY CONTROL KEY TO START", cx - 280, cy);
        } else if (game.matchState == Constants.STATE_FINISHED) {
            if (!crashPlayed) {
                ProceduralAudio.playCrash();
                crashPlayed = true;
            }
            String msg = "DRAW!";
            int winner = getWinner();
            if (winner == 1) msg = "PLAYER 1 WINS!";
            if (winner == 2) msg = "PLAYER 2 WINS!";
            
            font.draw(batch, msg, cx - 120, cy + 50);
            font.draw(batch, "PRESS ESC TO RETURN TO MENU", cx - 240, cy - 20);
            
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                game.setScreen(game.mainMenuScreen);
            }
        }
        
        if (game.gameMode == Constants.MODE_LOCAL_PVP && game.matchState != Constants.STATE_FINISHED) {
            // Split screen separator horizontal line in UI
            batch.end();
            sr.setProjectionMatrix(uiViewport.getCamera().combined);
            sr.begin(ShapeRenderer.ShapeType.Filled);
            sr.setColor(Color.WHITE);
            sr.rectLine(0, cy, uiViewport.getWorldWidth(), cy, 4);
            sr.end();
            batch.begin();
        }
        batch.end();
    }
    
    private int getWinner() {
        if (game.gameMode == Constants.MODE_NETWORK) return game.networkClient.matchWinner;
        else return game.localEngine.matchWinner;
    }
    
    private PlayerState getP1() {
        if (game.gameMode == Constants.MODE_NETWORK) return game.networkClient.matchStarted ? game.networkClient.currentPlayers[0] : null;
        else return game.localEngine.players[0];
    }
    
    private PlayerState getP2() {
        if (game.gameMode == Constants.MODE_NETWORK) return game.networkClient.matchStarted ? game.networkClient.currentPlayers[1] : null;
        else return game.localEngine.players[1];
    }
    
    private void updateTrails(PlayerState p1, PlayerState p2) {
        if (game.matchState == Constants.STATE_WAITING_FOR_INPUT) return; 
        
        if (p1.alive) p1Trail.add(new Vector2(p1.x, p1.y));
        if (p2.alive) p2Trail.add(new Vector2(p2.x, p2.y));
        
        while (p1Trail.size() > PlayerState.MAX_TRAIL_LENGTH / 3) p1Trail.remove(0); // Viewport adds vector per frame, length in pixels is larger. Adjusting ratio. 60 frames = 200px. So 1500px = roughly 450 frames.
        while (p2Trail.size() > PlayerState.MAX_TRAIL_LENGTH / 3) p2Trail.remove(0);
    }
    
    private void drawTrail(List<Vector2> trail, Color baseColor) {
        if (trail.size() < 2) return;
        for(int i=0; i<trail.size()-1; i+=2) {
            Vector2 pA = trail.get(i);
            Vector2 pB = trail.get(i+1);
            sr.setColor(new Color(baseColor.r, baseColor.g, baseColor.b, 0.2f));
            sr.rectLine(pA, pB, 15);
            sr.setColor(new Color(baseColor.r, baseColor.g, baseColor.b, 0.9f));
            sr.rectLine(pA, pB, 4);
        }
    }
    
    private void renderBike(PlayerState p, Color color) {
        sr.setColor(color);
        sr.circle(p.x, p.y, 8);
        sr.setColor(Color.WHITE);
        sr.circle(p.x, p.y, 4);
    }
    
    private void handleInput() {
        if (game.gameMode == Constants.MODE_NETWORK) {
            // Send P1 input via socket
            handleInputBinding(Input.Keys.W, Input.Keys.UP, Constants.INPUT_UP, -1);
            handleInputBinding(Input.Keys.S, Input.Keys.DOWN, Constants.INPUT_DOWN, -1);
            handleInputBinding(Input.Keys.A, Input.Keys.LEFT, Constants.INPUT_LEFT, -1);
            handleInputBinding(Input.Keys.D, Input.Keys.RIGHT, Constants.INPUT_RIGHT, -1);
            if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                game.networkClient.sendInput(Constants.INPUT_BOOST);
                ProceduralAudio.playBoost();
            }
            
        } else if (game.gameMode == Constants.MODE_LOCAL_BOT) {
            // Human (P1) uses Arrows (as requested)
            handleInputBinding(Input.Keys.UP, Input.Keys.UP, Constants.INPUT_UP, 0);
            handleInputBinding(Input.Keys.DOWN, Input.Keys.DOWN, Constants.INPUT_DOWN, 0);
            handleInputBinding(Input.Keys.LEFT, Input.Keys.LEFT, Constants.INPUT_LEFT, 0);
            handleInputBinding(Input.Keys.RIGHT, Input.Keys.RIGHT, Constants.INPUT_RIGHT, 0);
            if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                game.localEngine.submitInput(0, Constants.INPUT_BOOST);
                ProceduralAudio.playBoost();
            }
            
        } else if (game.gameMode == Constants.MODE_LOCAL_PVP) {
            // P1 uses WASD
            handleInputBinding(Input.Keys.W, -1, Constants.INPUT_UP, 0);
            handleInputBinding(Input.Keys.S, -1, Constants.INPUT_DOWN, 0);
            handleInputBinding(Input.Keys.A, -1, Constants.INPUT_LEFT, 0);
            handleInputBinding(Input.Keys.D, -1, Constants.INPUT_RIGHT, 0);
            if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                game.localEngine.submitInput(0, Constants.INPUT_BOOST);
                ProceduralAudio.playBoost();
            }
            
            // P2 uses ARROWS
            handleInputBinding(Input.Keys.UP, -1, Constants.INPUT_UP, 1);
            handleInputBinding(Input.Keys.DOWN, -1, Constants.INPUT_DOWN, 1);
            handleInputBinding(Input.Keys.LEFT, -1, Constants.INPUT_LEFT, 1);
            handleInputBinding(Input.Keys.RIGHT, -1, Constants.INPUT_RIGHT, 1);
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                game.localEngine.submitInput(1, Constants.INPUT_BOOST);
                ProceduralAudio.playBoost();
            }
        }
    }
    
    private void handleInputBinding(int key1, int key2, byte command, int targetLocalPlayer) {
        if (Gdx.input.isKeyJustPressed(key1) || (key2 != -1 && Gdx.input.isKeyJustPressed(key2))) {
            if (targetLocalPlayer == -1) game.networkClient.sendInput(command); // Network Mode
            else game.localEngine.submitInput(targetLocalPlayer, command); // Local Mode
        }
    }
    
    private void drawUI(String msg) {
        uiViewport.apply();
        batch.setProjectionMatrix(uiViewport.getCamera().combined);
        batch.begin();
        float cx = uiViewport.getWorldWidth() / 2f;
        float cy = uiViewport.getWorldHeight() / 2f;
        font.draw(batch, msg, cx - 200, cy);
        batch.end();
    }
    
    @Override
    public void dispose() {
        sr.dispose();
        batch.dispose();
        font.dispose();
    }
}
