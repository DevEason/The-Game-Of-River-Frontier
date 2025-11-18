package com.chess.Data;

/**
 * {@code DataMover}顾名思义，就是在<u>java运行内存</u>和<u>本地存储</u>之间搬运Data软件包中的对象的搬运工
 * <p>在启动程序的时候从src/resources/data/加载com.chess.Data软件包的所有对象
 * <p>在结束游戏的时候被调用，把Data/BattleData/的数据存储到src/resources/data文件夹里
 * <p>在退出程序的时候把com.chess.Data软件包中的所有对象存储到src/resources/data文件夹里
 */
public class DataMover {
    public static void loadData(){

    }
    public static void saveData(){

    }
}
