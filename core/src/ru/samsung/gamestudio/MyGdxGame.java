package ru.samsung.gamestudio;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector3;

import ru.samsung.gamestudio.screens.GameScreen;
import ru.samsung.gamestudio.screens.MenuScreen;
import ru.samsung.gamestudio.screens.SettingsScreen;

/**
 * Точка входа LibGDX: общие ресурсы и переключение экранов.
 * Каркас — как в 3-м спринте (MyGdxGame + FontBuilder + SpriteBatch).
 */
public class MyGdxGame extends Game {

    public BitmapFont largeWhiteFont;
    public BitmapFont commonWhiteFont;
    public BitmapFont commonBlackFont;

    public Vector3 touch;
    public SpriteBatch batch;
    public OrthographicCamera camera;

    public MenuScreen menuScreen;
    public SettingsScreen settingsScreen;
    public GameScreen gameScreen;

    @Override
    public void create() {
        largeWhiteFont = FontBuilder.generate(56, Color.WHITE, GameResources.FONT_PATH);
        commonWhiteFont = FontBuilder.generate(24, Color.WHITE, GameResources.FONT_PATH);
        commonBlackFont = FontBuilder.generate(24, Color.BLACK, GameResources.FONT_PATH);

        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, GameSettings.SCREEN_WIDTH, GameSettings.SCREEN_HEIGHT);
        touch = new Vector3();

        menuScreen = new MenuScreen(this);
        settingsScreen = new SettingsScreen(this);
        gameScreen = new GameScreen(this);

        setScreen(menuScreen);
    }

    @Override
    public void dispose() {
        batch.dispose();
        largeWhiteFont.dispose();
        commonWhiteFont.dispose();
        commonBlackFont.dispose();
    }
}
