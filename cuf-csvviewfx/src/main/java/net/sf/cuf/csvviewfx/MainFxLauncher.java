package net.sf.cuf.csvviewfx;

import javafx.application.Application;

/**
 * Launcher for the JavaFX application. This indirection avoids starting the
 * JavaFX {@link Application} subclass directly from a plain classpath launcher
 * script.
 */
public final class MainFxLauncher
{
    /**
     * Utility class.
     */
    private MainFxLauncher()
    {
    }

    /**
     * Main entry point for launcher scripts.
     *
     * @param pArgs startup arguments
     */
    public static void main(final String[] pArgs)
    {
        Application.launch(MainFx.class, pArgs);
    }
}


