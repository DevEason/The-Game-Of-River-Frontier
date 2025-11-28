package com.chess;

import com.chess.Game.DataManager;
import com.chess.UI.window.EntryWindow;
import com.chess.UI.window.GameWindow;

import static com.chess.UI.window.LoginWindow.getLoginWindow;
public class Main {
    static void main() {
        //getLoginWindow().openWindow();
        new GameWindow("test",false, EntryWindow.getEntryWindow()).openWindow();
    }
}