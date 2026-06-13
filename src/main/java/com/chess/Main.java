package com.chess;

import com.chess.Game.Audio.AudioLoader;
import com.chess.UI.window.LoginWindow;

public class Main {
    public static void main(String[] args) {
        AudioLoader.preloadAudio();
        LoginWindow.getLoginWindow().openWindow();
    }
}