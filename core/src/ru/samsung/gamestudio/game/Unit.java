package ru.samsung.gamestudio.game;

/**
 * Юнит на поле: координаты в клетках, здоровье, урон.
 * Аналог Person/Monster + HPController из 1-го спринта.
 */
public class Unit {
    public int x;
    public int y;
    public int hp;
    public final int maxHp;
    public final int damage;
    public final boolean isPlayer;
    public boolean alive = true;

    public Unit(int x, int y, int hp, int damage, boolean isPlayer) {
        this.x = x;
        this.y = y;
        this.hp = hp;
        this.maxHp = hp;
        this.damage = damage;
        this.isPlayer = isPlayer;
    }

    public void takeDamage(int amount) {
        hp -= amount;
        if (hp <= 0) {
            hp = 0;
            alive = false;
        }
    }

    public void moveTo(int newX, int newY) {
        x = newX;
        y = newY;
    }
}
