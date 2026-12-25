package ru.samsung.gamestudio.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;

import ru.samsung.gamestudio.GameResources;
import ru.samsung.gamestudio.GameSettings;
import ru.samsung.gamestudio.MyGdxGame;
import ru.samsung.gamestudio.components.ButtonView;
import ru.samsung.gamestudio.game.Board;
import ru.samsung.gamestudio.game.EnemyLogic;
import ru.samsung.gamestudio.game.TurnState;
import ru.samsung.gamestudio.game.Unit;

/**
 * Технический прототип пошаговой стратегии:
 * сетка, ход игрока (шаг или удар), ход врагов, победа/поражение.
 * Поле и юниты пока рисуются примитивами (ShapeRenderer), без спрайтов.
 */
public class GameScreen extends ScreenAdapter {

    private static final Color PLAYER_COLOR = new Color(0.25f, 0.55f, 1f, 1f);
    private static final Color ENEMY_COLOR = new Color(0.90f, 0.30f, 0.30f, 1f);

    private final MyGdxGame game;
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final Board board = new Board();

    private final Texture blackout;
    private final ButtonView menuButton;
    private final ButtonView restartButton;
    private final ButtonView resultMenuButton;

    private TurnState state = TurnState.PLAYER_TURN;

    public GameScreen(MyGdxGame game) {
        this.game = game;

        blackout = new Texture(GameResources.BLACKOUT_FULL_IMG_PATH);
        menuButton = new ButtonView(540, 1200, 150, 55, game.commonBlackFont,
                GameResources.BUTTON_SHORT_BG_IMG_PATH, "menu");
        restartButton = new ButtonView(140, 620, 440, 70, game.commonBlackFont,
                GameResources.BUTTON_LONG_BG_IMG_PATH, "restart");
        resultMenuButton = new ButtonView(140, 525, 440, 70, game.commonBlackFont,
                GameResources.BUTTON_LONG_BG_IMG_PATH, "menu");
    }

    /** Вызывается из меню перед показом экрана. */
    public void startNewGame() {
        board.reset();
        state = TurnState.PLAYER_TURN;
    }

    @Override
    public void render(float delta) {
        handleInput();

        game.camera.update();
        ScreenUtils.clear(0.07f, 0.08f, 0.12f, 1f);

        drawBoard();

        game.batch.setProjectionMatrix(game.camera.combined);
        game.batch.begin();

        game.commonWhiteFont.draw(
                game.batch,
                "HP: " + board.player.hp + "/" + board.player.maxHp
                        + "   Enemies: " + board.aliveEnemies(),
                30, 1235
        );
        menuButton.draw(game.batch);
        drawCentered(game.commonWhiteFont, "Tap a green cell to move, a red enemy to attack.", 150);

        if (state == TurnState.WIN || state == TurnState.LOSE) {
            game.batch.draw(blackout, 0, 0, GameSettings.SCREEN_WIDTH, GameSettings.SCREEN_HEIGHT);
            drawCentered(game.largeWhiteFont, state == TurnState.WIN ? "YOU WIN!" : "GAME OVER", 800);
            restartButton.draw(game.batch);
            resultMenuButton.draw(game.batch);
        }

        game.batch.end();
    }

    @Override
    public void dispose() {
        shapes.dispose();
    }

    // ---------- Ввод и логика ходов ----------

    private void handleInput() {
        if (!Gdx.input.justTouched()) {
            return;
        }

        game.touch = game.camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));
        float tx = game.touch.x;
        float ty = game.touch.y;

        if (state == TurnState.WIN || state == TurnState.LOSE) {
            if (restartButton.isHit(tx, ty)) {
                startNewGame();
            } else if (resultMenuButton.isHit(tx, ty)) {
                game.setScreen(game.menuScreen);
            }
            return;
        }

        if (menuButton.isHit(tx, ty)) {
            game.setScreen(game.menuScreen);
            return;
        }

        if (state != TurnState.PLAYER_TURN) {
            return;
        }

        float boardWidth = GameSettings.COLS * GameSettings.CELL_SIZE;
        float boardHeight = GameSettings.ROWS * GameSettings.CELL_SIZE;
        if (tx < GameSettings.BOARD_X || tx >= GameSettings.BOARD_X + boardWidth) {
            return;
        }
        if (ty < GameSettings.BOARD_Y || ty >= GameSettings.BOARD_Y + boardHeight) {
            return;
        }

        int col = (int) ((tx - GameSettings.BOARD_X) / GameSettings.CELL_SIZE);
        int row = (int) ((ty - GameSettings.BOARD_Y) / GameSettings.CELL_SIZE);

        if (!isAdjacentToPlayer(col, row)) {
            return;
        }

        Unit target = board.unitAt(col, row);
        if (target == null) {
            // Свободная соседняя клетка — шаг туда.
            if (board.isFree(col, row)) {
                board.player.moveTo(col, row);
                endPlayerTurn();
            }
        } else if (!target.isPlayer) {
            // Соседний враг — атака.
            target.takeDamage(board.player.damage);
            endPlayerTurn();
        }
    }

    private boolean isAdjacentToPlayer(int x, int y) {
        return board.player.alive
                && Math.abs(x - board.player.x) + Math.abs(y - board.player.y) == 1;
    }

    private void endPlayerTurn() {
        if (board.aliveEnemies() == 0) {
            state = TurnState.WIN;
            return;
        }

        state = TurnState.ENEMY_TURN;
        EnemyLogic.makeTurn(board);

        if (!board.player.alive) {
            state = TurnState.LOSE;
        } else {
            state = TurnState.PLAYER_TURN;
        }
    }

    // ---------- Отрисовка ----------

    private void drawCentered(BitmapFont font, String text, float baselineY) {
        font.setColor(Color.WHITE);
        GlyphLayout layout = new GlyphLayout(font, text);
        font.draw(game.batch, text, (GameSettings.SCREEN_WIDTH - layout.width) / 2f, baselineY);
    }

    private void drawBoard() {
        shapes.setProjectionMatrix(game.camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);

        // Рамка поля.
        shapes.setColor(0.08f, 0.10f, 0.16f, 1f);
        shapes.rect(
                GameSettings.BOARD_X - 8,
                GameSettings.BOARD_Y - 8,
                GameSettings.COLS * GameSettings.CELL_SIZE + 16,
                GameSettings.ROWS * GameSettings.CELL_SIZE + 16
        );

        // Клетки и подсветка доступных действий.
        for (int x = 0; x < GameSettings.COLS; x++) {
            for (int y = 0; y < GameSettings.ROWS; y++) {
                float px = GameSettings.BOARD_X + x * GameSettings.CELL_SIZE;
                float py = GameSettings.BOARD_Y + y * GameSettings.CELL_SIZE;
                float size = GameSettings.CELL_SIZE;

                if (board.isWall(x, y)) {
                    shapes.setColor(0.25f, 0.27f, 0.34f, 1f);
                } else if ((x + y) % 2 == 0) {
                    shapes.setColor(0.16f, 0.18f, 0.25f, 1f);
                } else {
                    shapes.setColor(0.19f, 0.21f, 0.29f, 1f);
                }
                shapes.rect(px + 2, py + 2, size - 4, size - 4);

                if (state == TurnState.PLAYER_TURN && isAdjacentToPlayer(x, y)) {
                    Unit target = board.unitAt(x, y);
                    if (target == null && board.isFree(x, y)) {
                        shapes.setColor(0.20f, 0.75f, 0.35f, 1f);
                        drawBorder(px + 4, py + 4, size - 8, 5);
                    } else if (target != null && !target.isPlayer) {
                        shapes.setColor(0.90f, 0.30f, 0.30f, 1f);
                        drawBorder(px + 4, py + 4, size - 8, 5);
                    }
                }
            }
        }

        // Юниты.
        if (board.player.alive) {
            drawUnit(board.player);
        }
        for (Unit enemy : board.enemies) {
            if (enemy.alive) {
                drawUnit(enemy);
            }
        }

        shapes.end();
    }

    private void drawBorder(float x, float y, float size, float thickness) {
        shapes.rect(x, y, size, thickness);
        shapes.rect(x, y + size - thickness, size, thickness);
        shapes.rect(x, y + thickness, thickness, size - 2 * thickness);
        shapes.rect(x + size - thickness, y + thickness, thickness, size - 2 * thickness);
    }

    private void drawUnit(Unit unit) {
        float size = GameSettings.CELL_SIZE;
        float centerX = GameSettings.BOARD_X + unit.x * size + size / 2f;
        float centerY = GameSettings.BOARD_Y + unit.y * size + size / 2f;

        shapes.setColor(unit.isPlayer ? PLAYER_COLOR : ENEMY_COLOR);
        shapes.circle(centerX, centerY, size * 0.32f, 24);

        // Полоска здоровья над юнитом.
        float barWidth = size * 0.72f;
        float barX = centerX - barWidth / 2f;
        float barY = GameSettings.BOARD_Y + unit.y * size + size - 14f;

        shapes.setColor(0.08f, 0.08f, 0.10f, 1f);
        shapes.rect(barX, barY, barWidth, 8f);
        shapes.setColor(0.25f, 0.85f, 0.40f, 1f);
        shapes.rect(barX, barY, barWidth * unit.hp / unit.maxHp, 8f);
    }
}
