package ru.samsung.gamestudio.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;

import ru.samsung.gamestudio.GameResources;
import ru.samsung.gamestudio.GameSettings;
import ru.samsung.gamestudio.MyGdxGame;
import ru.samsung.gamestudio.components.ButtonView;
import ru.samsung.gamestudio.components.TextView;
import ru.samsung.gamestudio.managers.MemoryManager;

/** Настройки (по образцу SettingsScreen из 9-й встречи 3-го спринта). */
public class SettingsScreen extends ScreenAdapter {

    private final MyGdxGame game;
    private final Texture background;

    private final TextView titleView;
    private final TextView soundSettingView;
    private final ButtonView returnButton;

    public SettingsScreen(MyGdxGame game) {
        this.game = game;

        background = new Texture(GameResources.BACKGROUND_IMG_PATH);

        GlyphLayout titleLayout = new GlyphLayout(game.largeWhiteFont, "SETTINGS");
        titleView = new TextView(
                game.largeWhiteFont,
                (GameSettings.SCREEN_WIDTH - titleLayout.width) / 2f,
                920,
                "SETTINGS"
        );

        soundSettingView = new TextView(game.commonWhiteFont, 220, 700, soundText());
        returnButton = new ButtonView(280, 520, 160, 70, game.commonBlackFont,
                GameResources.BUTTON_SHORT_BG_IMG_PATH, "back");
    }

    private String soundText() {
        return "sound: " + (MemoryManager.isSoundOn() ? "ON" : "OFF");
    }

    @Override
    public void render(float delta) {
        handleInput();

        game.camera.update();
        game.batch.setProjectionMatrix(game.camera.combined);
        ScreenUtils.clear(0.07f, 0.08f, 0.12f, 1f);

        game.batch.begin();
        game.batch.draw(background, 0, 0, GameSettings.SCREEN_WIDTH, GameSettings.SCREEN_HEIGHT);
        titleView.draw(game.batch);
        soundSettingView.draw(game.batch);
        returnButton.draw(game.batch);
        game.batch.end();
    }

    private void handleInput() {
        if (!Gdx.input.justTouched()) {
            return;
        }

        game.touch = game.camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));

        if (soundSettingView.isHit(game.touch.x, game.touch.y)) {
            MemoryManager.setSoundOn(!MemoryManager.isSoundOn());
            soundSettingView.setText(soundText());
        } else if (returnButton.isHit(game.touch.x, game.touch.y)) {
            game.setScreen(game.menuScreen);
        }
    }
}
