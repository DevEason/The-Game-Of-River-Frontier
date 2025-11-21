package com.chess.Game;

import com.chess.Account.AccountInfo;
import com.chess.Game.history.GameRecord;

import java.util.List;

/**
 * DataManager是数据管理器，这是和本地数据交互的管理器
 * 负责棋局创建与初始化（创建新的GameRecord对象并直接存储到listOfGameRecord）
 * 棋局保存、棋局加载、棋局数据管理
 * 辨析：DataManager是棋局数据的总管理员和搬运工，
 *      GameRecord是每一盘棋的数据池
 *      Move则是每一步走子情况的记录类
 */
public class DataManager {
    Data data;//当前用户的所有数据

    //单例模式，DataManager一个足矣
    static DataManager INSTANCE = new DataManager();
    private DataManager(){}
    public DataManager getGameManager(){
        return INSTANCE;
    }

    public List<GameRecord> getListOfGameRecord() {
        return data.listOfGameRecord();
    }
    public AccountInfo getAccountInfo(){
        return data.accountInfo();
    }

}
