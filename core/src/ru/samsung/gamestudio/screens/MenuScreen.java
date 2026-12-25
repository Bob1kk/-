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

/** Главное меню (по образцу MenuScreen из 3-го спринта). */
public class MenuScreen extends ScreenAdapter {

    private final MyGdxGame game;
    private final Texture background;

    private final TextView titleView;
    private final ButtonView playButton;
    private final ButtonView settingsButton;
    private final ButtonView exitButton;

    public MenuScreen(MyGdxGame game) {
        this.game = game;

        background = new Texture(GameResources.BACKGROUND_IMG_PATH);

        GlyphLayout titleLayout = new GlyphLayout(game.largeWhiteFont, "TURN STRATEGY");
        titleView = new TextView(
                game.largeWhiteFont,
                (GameSettings.SCREEN_WIDTH - titleLayout.width) / 2f,
                920,
                "TURN STRATEGY"
        );

        playButton = new ButtonView(140, 650, 440, 70, game.commonBlackFont,
                GameResources.BUTTON_LONG_BG_IMG_PATH, "play");
        settingsButton = new ButtonView(140, 555, 440, 70, game.commonBlackFont,
                GameResources.BUTTON_LONG_BG_IMG_PATH, "settings");
        exitButton = new ButtonView(140, 460, 440, 70, game.commonBlackFont,
                GameResources.BUTTON_LONG_BG_IMG_PATH, "exit");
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
        playButton.draw(game.batch);
        settingsButton.draw(game.batch);
        exitButton.draw(game.batch);
        game.batch.end();
    }

    private void handleInput() {
        if (!Gdx.input.justTouched()) {
            return;
        }

        game.touch = game.camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));

        if (playButton.isHit(game.touch.x, game.touch.y)) {
            game.gameScreen.startNewGame();
            game.setScreen(game.gameScreen);
        } else if (settingsButton.isHit(game.touch.x, game.touch.y)) {
            game.setScreen(game.settingsScreen);
        } else if (exitButton.isHit(game.touch.x, game.touch.y)) {
            Gdx.app.exit();
        }
    }
}
