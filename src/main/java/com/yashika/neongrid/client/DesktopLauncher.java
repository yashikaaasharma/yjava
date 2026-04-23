package com.yashika.neongrid.client;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.yashika.neongrid.shared.Constants;

/**
 * Desktop entry point for NeonGrid.
 * Author: Yashika Sharma
 */
public class DesktopLauncher {
    public static void main (String[] arg) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle(Constants.GAME_TITLE);
        config.setFullscreenMode(Lwjgl3ApplicationConfiguration.getDisplayMode());
        config.setForegroundFPS(60);
        config.setIdleFPS(60);
        config.useVsync(true);
        config.setBackBufferConfig(8, 8, 8, 8, 16, 0, 4); // Anti-aliasing
        
        // Quick placement hack for testing two clients
        if (arg.length > 0 && arg[0].equals("Client2")) {
            config.setWindowPosition(1000, 100);
        } else if (arg.length > 0 && arg[0].equals("Client1")) {
            config.setWindowPosition(100, 100);
        }
        
        new Lwjgl3Application(new NeonGridGame(), config);
    }
}
