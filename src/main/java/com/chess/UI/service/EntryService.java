package com.chess.UI.service;

import com.chess.Data.GameData.EachGame.SingleGameSetting.GameMode;
import com.chess.UI.window.GameWindow;

import static com.chess.UI.window.EntryWindow.getEntryWindow;

public class EntryService extends AbstractService{

    public void startGame(GameMode gameMode){
        new GameWindow(gameMode.toString()).openWindow();
        getEntryWindow().hideWindow();
    }
    public void login(){

    }
    public void seeHistory(){

    }
    public void openSetting(){

    }
}
