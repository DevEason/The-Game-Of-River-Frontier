package com.chess.UI.service;

import com.chess.Game.GameRecord.GameRecord;
import com.chess.UI.window.HistoryWindow;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class HistoryService extends AbstractService{
    /**
     * 生成刷新项目列表的KeyAdapter
     * @return Adapter
     */
    public KeyAdapter refreshListAdapter(){
        return new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                HistoryWindow.getHistoryWindow().initRecordList();
            }
        };
    }

    public void enterGame(GameRecord gameRecord){

    }

    public void deleteRecord(GameRecord gameRecord){

    }
}
