package com.yashika.neongrid.client;

import com.yashika.neongrid.server.NeonServer;
import com.yashika.neongrid.shared.Constants;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;

/**
 * Updated Main Menu Screen with Game Modes and Difficulties.
 * Author: Yashika Sharma
 */
public class MainMenuScreen extends ScreenAdapter {
    private final NeonGridGame game;
    private final SpriteBatch batch;
    private final ShapeRenderer shapeRenderer;
    private BitmapFont titleFont;
    private BitmapFont font;
    
    // Main Menu Buttons
    private final Rectangle btnPvE = new Rectangle(Gdx.graphics.getWidth() / 2f - 200, 500, 400, 50);
    private final Rectangle btnPvP = new Rectangle(Gdx.graphics.getWidth() / 2f - 200, 420, 400, 50);
    private final Rectangle btnHost = new Rectangle(Gdx.graphics.getWidth() / 2f - 200, 340, 400, 50);
    private final Rectangle btnJoin = new Rectangle(Gdx.graphics.getWidth() / 2f - 200, 260, 400, 50);
    private final Rectangle btnSet = new Rectangle(Gdx.graphics.getWidth() / 2f - 200, 180, 400, 50);
    private final Rectangle btnQuit = new Rectangle(Gdx.graphics.getWidth() / 2f - 200, 100, 400, 50);
    
    // Difficulty Sub-menu Buttons
    private final Rectangle btnEasy = new Rectangle(Gdx.graphics.getWidth() / 2f - 200, 500, 400, 50);
    private final Rectangle btnMed = new Rectangle(Gdx.graphics.getWidth() / 2f - 200, 400, 400, 50);
    private final Rectangle btnHard = new Rectangle(Gdx.graphics.getWidth() / 2f - 200, 300, 400, 50);
    private final Rectangle btnBack = new Rectangle(Gdx.graphics.getWidth() / 2f - 200, 200, 400, 50);
    
    private boolean showDifficultyMenu = false;
    private float time = 0;
    
    public MainMenuScreen(NeonGridGame game) {
        this.game = game;
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        generateFonts();
    }
    
    private void generateFonts() {
        try {
            FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("font.ttf"));
            FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
            parameter.size = 64;
            parameter.color = Color.CYAN;
            parameter.shadowColor = Color.BLUE;
            parameter.shadowOffsetX = 3;
            parameter.shadowOffsetY = 3;
            titleFont = generator.generateFont(parameter);
            
            parameter.size = 28;
            parameter.color = Color.WHITE;
            parameter.shadowColor = Color.BLACK;
            parameter.shadowOffsetX = 1;
            parameter.shadowOffsetY = 1;
            font = generator.generateFont(parameter);
            
            generator.dispose();
        } catch (Exception e) {
            titleFont = new BitmapFont();
            titleFont.getData().setScale(3f);
            font = new BitmapFont();
            font.getData().setScale(1.5f);
        }
    }
    
    @Override
    public void render(float delta) {
        time += delta;
        Gdx.gl.glClearColor(0.05f, 0.05f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        
        drawBackground();
        handleInput();
        
        float w = Gdx.graphics.getWidth();
        
        batch.begin();
        titleFont.draw(batch, "NEON GRID", w / 2f - 200, 700);
        batch.end();
        
        if (showDifficultyMenu) {
            drawButton(btnEasy, "EASY BOT");
            drawButton(btnMed, "MEDIUM BOT");
            drawButton(btnHard, "HARD BOT");
            drawButton(btnBack, "BACK");
        } else {
            drawButton(btnPvE, "LOCAL PRACTICE");
            drawButton(btnPvP, "LOCAL PVP SPLIT");
            drawButton(btnHost, "NETWORK HOST");
            drawButton(btnJoin, "NETWORK JOIN");
            drawButton(btnSet, "SETTINGS");
            drawButton(btnQuit, "QUIT GAME");
        }
    }
    
    private void drawButton(Rectangle rect, String text) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        // Hover effect
        Vector3 mouse = new Vector3(Gdx.input.getX(), Gdx.graphics.getHeight() - Gdx.input.getY(), 0);
        if (rect.contains(mouse.x, mouse.y)) {
            shapeRenderer.setColor(new Color(0.2f, 0.9f, 1.0f, 0.5f));
        } else {
            shapeRenderer.setColor(new Color(0.1f, 0.5f, 0.9f, 0.3f));
        }
        
        shapeRenderer.rect(rect.x, rect.y, rect.width, rect.height);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
        
        batch.begin();
        font.draw(batch, text, rect.x + 20, rect.y + 35);
        batch.end();
    }
    
    private void handleInput() {
        if (!Gdx.input.justTouched()) return;
        
        Vector3 touch = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        touch.y = Gdx.graphics.getHeight() - touch.y;
        
        if (showDifficultyMenu) {
            if (btnEasy.contains(touch.x, touch.y)) startGame(Constants.MODE_LOCAL_BOT, Constants.BOT_EASY);
            else if (btnMed.contains(touch.x, touch.y)) startGame(Constants.MODE_LOCAL_BOT, Constants.BOT_MEDIUM);
            else if (btnHard.contains(touch.x, touch.y)) startGame(Constants.MODE_LOCAL_BOT, Constants.BOT_HARD);
            else if (btnBack.contains(touch.x, touch.y)) showDifficultyMenu = false;
        } else {
            if (btnPvE.contains(touch.x, touch.y)) showDifficultyMenu = true;
            else if (btnPvP.contains(touch.x, touch.y)) startGame(Constants.MODE_LOCAL_PVP, -1);
            else if (btnHost.contains(touch.x, touch.y)) {
                new Thread(() -> new NeonServer().start()).start();
                try { Thread.sleep(200); } catch (Exception e) {}
                if (game.networkClient.connect("127.0.0.1")) {
                    game.gameMode = Constants.MODE_NETWORK;
                    switchToGame();
                }
            }
            else if (btnJoin.contains(touch.x, touch.y)) {
                if (game.networkClient.connect("127.0.0.1")) {
                    game.gameMode = Constants.MODE_NETWORK;
                    switchToGame();
                }
            }
            else if (btnSet.contains(touch.x, touch.y)) {
                if (game.settingsScreen == null) game.settingsScreen = new SettingsScreen(game);
                game.setScreen(game.settingsScreen);
            }
            else if (btnQuit.contains(touch.x, touch.y)) {
                Gdx.app.exit();
            }
        }
    }
    
    private void startGame(int mode, int botDiff) {
        game.gameMode = mode;
        game.botDifficulty = botDiff;
        game.matchState = Constants.STATE_WAITING_FOR_INPUT;
        switchToGame();
    }
    
    private void switchToGame() {
        game.gameScreen = new GameScreen(game); // Recreate for fresh state
        game.setScreen(game.gameScreen);
    }
    
    private void drawBackground() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(new Color(0.2f, 0.0f, 0.4f, 0.5f));
        
        float width = Gdx.graphics.getWidth();
        float height = Gdx.graphics.getHeight();
        
        float perspective = (float) Math.sin(time) * 10f;
        for (int i = 0; i < width; i += 40) {
            shapeRenderer.line(i, 0, i + perspective * (i - width / 2f) * 0.01f, height);
        }
        for (int i = 0; i < height; i += 40) {
            shapeRenderer.line(0, i - (time * 50) % 40, width, i - (time * 50) % 40);
        }
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }
    
    @Override
    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        titleFont.dispose();
        font.dispose();
    }
}
