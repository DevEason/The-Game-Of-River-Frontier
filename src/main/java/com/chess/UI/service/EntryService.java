package com.chess.UI.service;

import com.chess.UI.window.AbstractWindow;

import static com.chess.UI.window.HistoryWindow.getHistoryWindow;

public class EntryService extends AbstractService{

    public void seeHistory(AbstractWindow<?> parent){
        parent.hideWindow();
        getHistoryWindow().openWindow();
    }

}
