package ru.samsung.gamestudio.managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

/**
 * Сохранение настроек через Preferences.
 * Идея из 10-й встречи (MemoryManager) и 4-го спринта.
 */
public class MemoryManager {

    private static final Preferences prefs = Gdx.app.getPreferences("TurnStrategySaves");

    public static boolean isSoundOn() {
        return prefs.getBoolean("sound", true);
    }

    public static void setSoundOn(boolean on) {
        prefs.putBoolean("sound", on);
        prefs.flush();
    }
}
