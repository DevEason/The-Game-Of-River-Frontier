package com.chess.UI.service;

import com.chess.Game.Data;
import com.chess.Game.GameRecord.GameMode;
import com.chess.Game.GameRecord.GameRecord;
import com.chess.Game.GameRecord.State;
import com.chess.UI.window.GameWindow;
import com.chess.UI.window.HistoryWindow;

import javax.swing.*;
import java.awt.*;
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
        if(State.isOver(gameRecord.listOfState.getLast())){
            new GameWindow(GameMode.seeHistory,HistoryWindow.getHistoryWindow(), gameRecord, null).openWindow();
        }else{
            new GameWindow(gameRecord.gameMode,HistoryWindow.getHistoryWindow(), gameRecord, gameRecord.myPart).openWindow();
        }
        HistoryWindow.getHistoryWindow().hideWindow();
    }

    //删除记录
    public void deleteRecord(GameRecord gameRecord){
        UIManager.put("OptionPane.messageFont", new Font("微软雅黑", Font.PLAIN, 18));
        UIManager.put("OptionPane.buttonFont", new Font("黑体", Font.BOLD,16));
        int option = JOptionPane.showOptionDialog(HistoryWindow.getHistoryWindow(),
                "<html><font color = 'red'>确认删除\"" + gameRecord.gameName + "\"游戏记录吗？</font>" +
                        "<br><font color = 'orange'>删除后可能改变棋力等级及其他数据</font></html>","提示",
                JOptionPane.YES_NO_OPTION,JOptionPane.INFORMATION_MESSAGE, AccountService.icon,
                new String[]{"确认删除", "取消"},"确认删除");
        if(option == JOptionPane.YES_OPTION) {
            if(gameRecord.gameMode == GameMode.playWithAI &&
                    State.isWin(gameRecord.myPart, gameRecord.listOfState.getLast())) Data.data.accountInfo.winAI--;
            if(gameRecord.gameMode == GameMode.playOnWebsite &&
                    State.isWin(gameRecord.myPart, gameRecord.listOfState.getLast())) Data.data.accountInfo.winOnline--;
            Data.data.listOfGameRecord.removeIf(record -> record != null && record.gameID == gameRecord.gameID);
            Data.data.listOfGameRecord.forEach(record -> record.gameID = Data.data.listOfGameRecord.indexOf(record));
            Data.updateGameResult(); Data.updateChessLevel();
            HistoryWindow.getHistoryWindow().refreshText();
            HistoryWindow.getHistoryWindow().initRecordList();
        }
    }
}
