package com.bankingsystem;

/**
 * Launcher class to work around JavaFX runtime components issue.
 * This class doesn't extend Application, so it can be run without
 * JavaFX being on the module path at startup.
 */
public class Launcher {
    public static void main(String[] args) {
        Main.main(args);
    }
}
