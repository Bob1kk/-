package ru.samsung.gamestudio;

public class GameSettings {
    public static final int SCREEN_WIDTH = 720;
    public static final int SCREEN_HEIGHT = 1280;

    // Поле 6 x 8 клеток по 90 px. Снизу оставляем место под подсказку, сверху — под HUD.
    public static final int COLS = 6;
    public static final int ROWS = 8;
    public static final int CELL_SIZE = 90;
    public static final int BOARD_X = (SCREEN_WIDTH - COLS * CELL_SIZE) / 2;
    public static final int BOARD_Y = 200;
}
