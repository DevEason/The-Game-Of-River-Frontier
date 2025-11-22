package com.chess;

import com.chess.Game.DataManager;

import static com.chess.UI.window.LoginWindow.getLoginWindow;


public class Main {
    static void main() throws Exception {
        DataManager.loadData();
        getLoginWindow().openWindow();
    }
}
