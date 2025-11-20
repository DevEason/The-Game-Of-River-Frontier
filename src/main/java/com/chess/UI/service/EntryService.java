package com.chess.UI.service;

import com.chess.Game.SingleGameConfig.GameMode;
import com.chess.UI.dialog.AccountDialog;
import com.chess.UI.window.AbstractWindow;
import com.chess.UI.window.GameWindow;
import com.chess.UI.window.HistoryWindow;
import com.chess.UI.window.SettingWindow;

import static com.chess.UI.window.EntryWindow.getEntryWindow;

public class EntryService extends AbstractService{

    public void startGame(GameMode gameMode){
        new GameWindow(gameMode.toString()).openWindow();
        hideEntryWindow();
    }
    public void setAccount(AbstractWindow<?> window){
        new AccountDialog(window).openDialog();
    }
    public void seeHistory(){
        new HistoryWindow().openWindow();
        hideEntryWindow();
    }
    public void openSetting(){
        new SettingWindow().openWindow();
        hideEntryWindow();
    }

    private void hideEntryWindow(){
        getEntryWindow().hideWindow();
    }
}
