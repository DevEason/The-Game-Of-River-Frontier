package com.chess;

import com.chess.Game.GameRecord.GameMode;
import com.chess.UI.window.EntryWindow;
import com.chess.UI.window.GameWindow;

public class Main {
    static void main() {
        //LoginWindow.getLoginWindow().openWindow();
        new GameWindow(GameMode.test,EntryWindow.getEntryWindow()).openWindow();
    }
}