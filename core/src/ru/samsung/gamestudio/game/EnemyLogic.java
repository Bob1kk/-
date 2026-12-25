package ru.samsung.gamestudio.game;

/**
 * Логика хода врагов: если враг рядом с игроком — бьёт,
 * иначе делает один шаг к игроку (сначала по X, потом по Y).
 */
public class EnemyLogic {

    public static void makeTurn(Board board) {
        for (Unit enemy : board.enemies) {
            if (!enemy.alive || !board.player.alive) {
                continue;
            }

            if (Board.isAdjacent(enemy, board.player)) {
                board.player.takeDamage(enemy.damage);
                continue;
            }

            int dx = Integer.compare(board.player.x, enemy.x);
            int dy = Integer.compare(board.player.y, enemy.y);

            if (dx != 0 && board.isFree(enemy.x + dx, enemy.y)) {
                enemy.moveTo(enemy.x + dx, enemy.y);
            } else if (dy != 0 && board.isFree(enemy.x, enemy.y + dy)) {
                enemy.moveTo(enemy.x, enemy.y + dy);
            }
        }
    }
}
