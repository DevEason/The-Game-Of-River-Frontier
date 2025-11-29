package com.chess;

import com.chess.UI.window.LoginWindow;

public class Main {
    static void main() {
        LoginWindow.getLoginWindow().openWindow();
        //new GameWindow(GameMode.test,EntryWindow.getEntryWindow()).openWindow();
    }
}