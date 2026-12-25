package ru.samsung.gamestudio.game;

import java.util.ArrayList;
import java.util.List;

import ru.samsung.gamestudio.GameSettings;

/**
 * Игровое поле: стены, игрок и враги.
 * Идея клеток и препятствий (Cell / EmptyCell / Mountain) — из 1-го спринта.
 */
public class Board {

    public final boolean[][] walls = new boolean[GameSettings.COLS][GameSettings.ROWS];
    public Unit player;
    public final List<Unit> enemies = new ArrayList<>();

    public Board() {
        reset();
    }

    /** Начать новый бой: расставить стены, игрока и врагов. */
    public void reset() {
        for (int x = 0; x < GameSettings.COLS; x++) {
            for (int y = 0; y < GameSettings.ROWS; y++) {
                walls[x][y] = false;
            }
        }

        // Несколько препятствий, чтобы враги обходили их, а не шли по прямой.
        walls[2][2] = true;
        walls[3][2] = true;
        walls[1][4] = true;
        walls[4][4] = true;

        player = new Unit(2, 0, 12, 4, true);

        enemies.clear();
        enemies.add(new Unit(1, 6, 6, 2, false));
        enemies.add(new Unit(4, 7, 6, 2, false));
        enemies.add(new Unit(3, 4, 8, 3, false));
    }

    public boolean inside(int x, int y) {
        return x >= 0 && x < GameSettings.COLS && y >= 0 && y < GameSettings.ROWS;
    }

    public boolean isWall(int x, int y) {
        return inside(x, y) && walls[x][y];
    }

    /** Живой юнит в клетке или null. */
    public Unit unitAt(int x, int y) {
        if (player.alive && player.x == x && player.y == y) {
            return player;
        }
        for (Unit enemy : enemies) {
            if (enemy.alive && enemy.x == x && enemy.y == y) {
                return enemy;
            }
        }
        return null;
    }

    /** Клетка внутри поля, без стены и без юнита. */
    public boolean isFree(int x, int y) {
        return inside(x, y) && !walls[x][y] && unitAt(x, y) == null;
    }

    public static boolean isAdjacent(Unit a, Unit b) {
        return Math.abs(a.x - b.x) + Math.abs(a.y - b.y) == 1;
    }

    public int aliveEnemies() {
        int count = 0;
        for (Unit enemy : enemies) {
            if (enemy.alive) {
                count++;
            }
        }
        return count;
    }
}
