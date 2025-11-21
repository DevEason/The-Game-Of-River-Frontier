package com.chess;

import static com.chess.UI.window.LoginWindow.getLoginWindow;


public class Main {
    static void main() throws Exception {
        DataMover.loadData();
        getLoginWindow().openWindow();
    }
}
