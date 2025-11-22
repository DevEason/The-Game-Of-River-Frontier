package com.chess.Game;

import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.nio.file.Files;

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
    //data对象是当前用户的所有数据
    //data对象设为公开且静态以后，可以在任何地方通过DataManager.data进行读写
    //相应地，listOfGameRecord和accountInfo就不需要getter和setter了
    //直接DataManager.data.listOfGameRecord()读写listOfGameRecord
    //直接DataManager.Data.accountInfo()读写accountInfo
    //注意访问record数据的时候要在最后加上圆括号，因为本质上还是使用getter和setter，
    //只是由编译器帮我们写。所以这是语法糖
    public static Data data;

    //单例模式，DataManager是工具类，一个足矣（甚至一个都不需要，后续如果真的完全不用，就直接去除下方三行代码）
    static DataManager INSTANCE = new DataManager();
    private DataManager(){}
    public static DataManager getDataManager(){return INSTANCE;}

    public static void loadData(String userName) throws IOException, ClassNotFoundException {
        ObjectInputStream objectInputStream = new ObjectInputStream(
                Files.newInputStream(new File("/user/"+userName+"data").toPath()));
        data = (Data) objectInputStream.readObject();
        objectInputStream.close();
    }

//    public static boolean checkUserNameExist(String userName){
//        if(data.accountInfo().user().userName().equals(userName))
//    }

    public static void saveData(){

    }

    //内部枚举类，但是可以通过类名被外部访问
    public enum DataExceptionType {
        UserNotFound,
        OnlyDataNotFound,
        DataBeDamaged
    }
}
