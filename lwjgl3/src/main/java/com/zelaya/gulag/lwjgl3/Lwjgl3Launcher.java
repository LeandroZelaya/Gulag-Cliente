package com.zelaya.gulag.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.zelaya.gulag.Main;
import com.zelaya.gulag.utiles.Config;

public class Lwjgl3Launcher {
    public static void main(String[] args) {
        if (StartupHelper.startNewJvmIfRequired()) return;
        createApplication();
    }

    private static Lwjgl3Application createApplication() {
        return new Lwjgl3Application(new Main(), getDefaultConfiguration());
    }

    private static Lwjgl3ApplicationConfiguration getDefaultConfiguration() {
        Lwjgl3ApplicationConfiguration configuration = new Lwjgl3ApplicationConfiguration();
        configuration.setTitle("Gulag");

        configuration.useVsync(true);
        configuration.setForegroundFPS(60);

        configuration.setWindowedMode(Config.ANCHO, Config.ALTO);
        configuration.setResizable(false);
        configuration.setWindowIcon("libgdx.png");

        return configuration;
    }
}
