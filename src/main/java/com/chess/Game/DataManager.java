package com.chess.Game;

import com.chess.Account.AccountInfo;
import com.chess.Game.history.GameRecord;

import java.util.List;

/**
 *<p> 1. {@code DataManager}是{@code Data}类的管理器
 *<p> 负责棋局创建与初始化（创建新的{@code GameRecord}对象并存储到{@code List<GameRecord>}中）
 *<p> 棋局保存、加载、数据管理
 *<p> 2. 辨析
 *<p> {@code DataManager}是数据管家和搬运工，在内存和硬盘之间搬运各个账户的{@code Data}对象
 *<p> {@code Data}每一个账户都有且仅有一个的数据对象
 *<p> └──{@code AccountInfo}是<b>账户信息</b>与<b>全局设置</b>
 *<p> └──{@code List<GameRecord>}是所有棋局的数据集合
 *<p> <pre>    └──{@code GameRecord}是一盘棋的数据池
 *        └──{@code List<Move>}一盘棋所有走子情况的集合
 *            └──{@code Move}是一步走子的情况
 */
public class DataManager {
    Data data;//当前用户的所有数据

    //单例模式，DataManager一个足矣
    static DataManager INSTANCE = new DataManager();
    private DataManager(){}
    public DataManager getGameManager(){
        return INSTANCE;
    }

    public static void loadData(){

    }
    public static void saveData(){

    }

    public List<GameRecord> getListOfGameRecord() {
        return data.listOfGameRecord();
    }
    public AccountInfo getAccountInfo(){
        return data.accountInfo();
    }

}
