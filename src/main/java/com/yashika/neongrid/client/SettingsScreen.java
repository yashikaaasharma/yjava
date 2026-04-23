package com.yashika.neongrid.client;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;

public class SettingsScreen extends ScreenAdapter {
    private final NeonGridGame game;
    private final SpriteBatch batch;
    private final ShapeRenderer sr;
    private BitmapFont font;
    
    private final Rectangle btnTheme1 = new Rectangle(Gdx.graphics.getWidth() / 2f - 200, 500, 400, 50);
    private final Rectangle btnTheme2 = new Rectangle(Gdx.graphics.getWidth() / 2f - 200, 400, 400, 50);
    private final Rectangle btnBack = new Rectangle(Gdx.graphics.getWidth() / 2f - 200, 200, 400, 50);
    
    public SettingsScreen(NeonGridGame game) {
        this.game = game;
        this.batch = new SpriteBatch();
        this.sr = new ShapeRenderer();
        try {
            com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator generator = new com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator(Gdx.files.internal("font.ttf"));
            com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter parameter = new com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter();
            parameter.size = 28;
            parameter.color = Color.WHITE;
            font = generator.generateFont(parameter);
            generator.dispose();
        } catch (Exception e) {
            font = new BitmapFont();
            font.getData().setScale(1.5f);
        }
    }
    
    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.05f, 0.05f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        
        handleInput();
        
        drawButton(btnTheme1, "THEME: SYNTHWAVE");
        drawButton(btnTheme2, "THEME: MATRIX");
        drawButton(btnBack, "BACK");
    }
    
    private void drawButton(Rectangle rect, String text) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sr.begin(ShapeRenderer.ShapeType.Filled);
        
        Vector3 mouse = new Vector3(Gdx.input.getX(), Gdx.graphics.getHeight() - Gdx.input.getY(), 0);
        if (rect.contains(mouse.x, mouse.y)) {
            sr.setColor(new Color(0.2f, 0.9f, 1.0f, 0.5f));
        } else {
            sr.setColor(new Color(0.1f, 0.5f, 0.9f, 0.3f));
        }
        
        sr.rect(rect.x, rect.y, rect.width, rect.height);
        sr.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
        
        batch.begin();
        font.draw(batch, text, rect.x + 20, rect.y + 35);
        batch.end();
    }
    
    private void handleInput() {
        if (!Gdx.input.justTouched()) return;
        
        Vector3 touch = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        touch.y = Gdx.graphics.getHeight() - touch.y;
        
        if (btnTheme1.contains(touch.x, touch.y)) {
            game.p1Color = new Color(0.1f, 1.0f, 0.9f, 1f); // Cyan
            game.p2Color = new Color(1.0f, 0.1f, 0.6f, 1f); // Pink
        }
        else if (btnTheme2.contains(touch.x, touch.y)) {
            game.p1Color = new Color(0.2f, 1.0f, 0.2f, 1f); // Green
            game.p2Color = new Color(0.7f, 0.0f, 1.0f, 1f); // Purple
        }
        else if (btnBack.contains(touch.x, touch.y)) {
            game.setScreen(game.mainMenuScreen);
        }
    }
    
    @Override
    public void dispose() {
        batch.dispose();
        sr.dispose();
        font.dispose();
    }
}
